package eu.javaspecialists.tjsn.issue339;

public class JavaPuzzler2 {
    private static class WelcomeScript {
        static {
            var hello = Thread.startVirtualThread(() ->
                    System.out.println("Hello world"));
            try {
                hello.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String... args) {
        new WelcomeScript();
    }
}