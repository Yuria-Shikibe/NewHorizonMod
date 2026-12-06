package newhorizon.expand.net.packet;

import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.io.TypeIO;
import mindustry.net.Packet;

public class LongInfoMessageCallPacket extends Packet {
    public static ClientHandler clientHandler;

    public String message;
    private byte[] DATA;

    public interface ClientHandler {
        void show(String message);
    }

    public LongInfoMessageCallPacket() {
        this.DATA = NODATA;
    }

    public void write(Writes WRITE) {
        TypeIO.writeString(WRITE, this.message);
    }

    public void read(Reads READ, int LENGTH) {
        this.DATA = READ.b(LENGTH);
    }

    public void handled() {
        BAIS.setBytes(this.DATA);
        this.message = TypeIO.readString(READ);
    }

    public void handleClient() {
        if (clientHandler != null) clientHandler.show(message);
    }
}