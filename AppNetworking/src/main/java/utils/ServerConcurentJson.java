package utils;

import jsonprotocol.AppServicesJsonWorker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.IServices;

import java.net.Socket;

public class ServerConcurentJson extends  AbsConcurrentServer{
    private IServices server;
    private static Logger logger = LogManager.getLogger(ServerConcurentJson.class);
    public ServerConcurentJson(int port, IServices chatServer) {
        super(port);
        this.server = chatServer;
        logger.info("Chat-ChatJsonConcurrentServer");
    }

    @Override
    protected Thread createWorker(Socket client) {
        AppServicesJsonWorker worker=new AppServicesJsonWorker(server, client);

        Thread tw=new Thread(worker);
        return tw;
    }
}
