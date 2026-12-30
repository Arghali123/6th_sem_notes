import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class ChannelAdaper {
    public static void main(String[] args) throws Exception{
        
        try(FileChannel channel=FileChannel.open(Path.of("message.txt"), StandardOpenOption.READ))
        {

            InputStream input=Channels.newInputStream(channel);

            byte[] data=input.readAllBytes();

            System.out.println(new String(data,StandardCharsets.UTF_8));
        }
    }
}
