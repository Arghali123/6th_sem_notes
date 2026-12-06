import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Sockets {
    public static void main(String[] args) {
        try{
            ServerSocket serverSocket=new ServerSocket(50001);

            System.out.println("Server is running....");

            Socket clientSocket=serverSocket.accept();

            PrintWriter out=new PrintWriter(clientSocket.getOutputStream(),true);

            out.println("Message to client");

            System.out.println("Client connected: "+clientSocket.getInetAddress());

            clientSocket.close();
            serverSocket.close();
        }catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}
