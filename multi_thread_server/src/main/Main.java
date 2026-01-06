package server;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5555;
        int threads = args.length > 1 ? Integer.parseInt(args[1]) : Runtime.getRuntime().availableProcessors() * 2;

        Server server = new Server(port, threads);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
    }
}
