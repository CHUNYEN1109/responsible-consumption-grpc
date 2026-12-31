package dissys.ca1dis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import generated.grpc.productTrackService.ProductReply;
import generated.grpc.productTrackService.ProductRequest;
import generated.grpc.productTrackService.ProductTrackGrpc;
import generated.grpc.sustainableActivityService.ActivityReply;
import generated.grpc.sustainableActivityService.ActivityRequest;
import generated.grpc.sustainableActivityService.ActivityType;
import generated.grpc.virtualPetService.VirtualPetReply;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import userAndServer.RCPgameClient;

/**
 * Runs all four services on an in-process server and calls them through
 * RCPgameClient, the same client the GUI uses.
 */
class ServicesTest {

    private Server server;
    private ManagedChannel channel;
    private RCPgameClient client;

    @BeforeEach
    void start() throws Exception {
        String name = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder.forName(name).directExecutor()
                .addService(new LoginServer())
                .addService(new ProducttrackServer())
                .addService(new SustainableTrackServer())
                .addService(new VirtualPetServer())
                .build().start();
        channel = InProcessChannelBuilder.forName(name).directExecutor().build();
        client = new RCPgameClient(channel);
    }

    @AfterEach
    void stop() throws Exception {
        channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        server.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
    }

    // ---- Login (unary) ----

    @Test
    void loginSucceedsWithCorrectPassword() {
        assertTrue(client.loginfunction("u1", "password1"));
        assertTrue(client.loginfunction("u2", "password2"));
    }

    @Test
    void loginFailsWithWrongPasswordOrUnknownUser() {
        assertFalse(client.loginfunction("u1", "password2"));
        assertFalse(client.loginfunction("nobody", "password1"));
        assertFalse(client.loginfunction("", ""));
    }

    @Test
    void loginDoesNotTrimPassword() {
        assertFalse(client.loginfunction("u1", " password1 "));
    }

    // ---- ProductTrack (bidirectional streaming) ----

    @Test
    void knownProductReturnsDetails() throws Exception {
        ProductReply reply = lookUp("A01");
        assertTrue(reply.getFound());
        assertEquals("A01", reply.getProductId());
        assertEquals("Zara", reply.getManufacturer());
        assertEquals("Cotton", reply.getDescription());
        assertEquals(7.8, reply.getCarbon(), 1e-9);
        assertEquals(-7, reply.getImpactPoint());
    }

    @Test
    void unknownProductIsMarkedNotFound() throws Exception {
        ProductReply reply = lookUp("A99");
        assertFalse(reply.getFound());
        assertEquals("A99", reply.getProductId());
    }

    @Test
    void oneStreamAnswersEveryIdIncludingUnknownOnes() throws Exception {
        List<ProductReply> replies = new ArrayList<>();
        CompletableFuture<Void> done = new CompletableFuture<>();
        StreamObserver<ProductRequest> requests = ProductTrackGrpc.newStub(channel)
                .purchaseTrack(new StreamObserver<ProductReply>() {
                    @Override
                    public void onNext(ProductReply r) {
                        replies.add(r);
                    }

                    @Override
                    public void onError(Throwable t) {
                        done.completeExceptionally(t);
                    }

                    @Override
                    public void onCompleted() {
                        done.complete(null);
                    }
                });
        for (String id : new String[]{"A01", "XX", "A03"}) {
            requests.onNext(ProductRequest.newBuilder().setProductId(id).build());
        }
        requests.onCompleted();
        done.get(5, TimeUnit.SECONDS);

        assertEquals(3, replies.size());
        assertTrue(replies.get(0).getFound());
        assertFalse(replies.get(1).getFound());
        assertTrue(replies.get(2).getFound());
        assertEquals("Uniqlo", replies.get(2).getManufacturer());
    }

    // ---- ActivityTrack (client streaming) ----

    @Test
    void activitiesAreSummed() throws Exception {
        ActivityReply reply = track(ActivityType.WALK, ActivityType.METRO, ActivityType.BUS, ActivityType.WALK);
        assertEquals(5, reply.getPersonalCredit().getTotalCredit()); // 2 + 1 + 0 + 2
        assertEquals(-0.4, reply.getSummary().getCarbon(), 1e-9);   // -0.5 + 0.2 + 0.4 - 0.5
        assertTrue(reply.getDay().matches("\\d{2}-\\d{2}-\\d{4}"), reply.getDay());
    }

    @Test
    void emptyActivityStreamGivesZeroTotals() throws Exception {
        ActivityReply reply = track();
        assertEquals(0, reply.getPersonalCredit().getTotalCredit());
        assertEquals(0.0, reply.getSummary().getCarbon(), 1e-9);
    }

    // ---- VirtualPet (server streaming) ----

    @Test
    void petStatusIsReturnedAndStreamCompletes() throws Exception {
        List<VirtualPetReply> replies = new ArrayList<>();
        CompletableFuture<Void> done = new CompletableFuture<>();
        client.getVirtualStatus(replies::add, done::completeExceptionally, () -> done.complete(null));
        done.get(5, TimeUnit.SECONDS);

        assertEquals(1, replies.size());
        assertEquals(7, replies.get(0).getLevel());
        assertEquals(5, replies.get(0).getPersonalCredit().getTotalCredit());
    }

    // ---- helpers ----

    private ProductReply lookUp(String id) throws Exception {
        List<ProductReply> replies = new ArrayList<>();
        CompletableFuture<Void> done = new CompletableFuture<>();
        client.productTrack(id, replies::add, done::completeExceptionally, () -> done.complete(null));
        done.get(5, TimeUnit.SECONDS);
        assertEquals(1, replies.size());
        return replies.get(0);
    }

    private ActivityReply track(ActivityType... types) throws Exception {
        CompletableFuture<ActivityReply> reply = new CompletableFuture<>();
        CompletableFuture<Void> done = new CompletableFuture<>();
        StreamObserver<ActivityRequest> requests = client.activityTrack(
                reply::complete, done::completeExceptionally, () -> done.complete(null));
        for (ActivityType t : types) {
            requests.onNext(ActivityRequest.newBuilder().setActivityType(t).build());
        }
        requests.onCompleted();
        done.get(5, TimeUnit.SECONDS);
        return reply.get(5, TimeUnit.SECONDS);
    }
}
