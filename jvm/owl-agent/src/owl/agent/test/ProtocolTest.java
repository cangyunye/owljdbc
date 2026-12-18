package owl.agent.test;

import owl.agent.DateTimeValue;
import owl.agent.Protocol;
import owl.agent.ValueCodec;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** DATETIME 入参解码回归：必须保留毫秒与完整亚秒纳秒。 */
public class ProtocolTest {
    static int fails = 0;
    static void check(boolean ok, String name) {
        if (!ok) { System.out.println("FAIL " + name); fails++; }
    }
    public static void main(String[] a) {
        long millis = 1700000000123L;
        int nanos = 123456789;
        ByteBuffer bb = ByteBuffer.allocate(15).order(ByteOrder.LITTLE_ENDIAN);
        bb.put((byte) ValueCodec.DATETIME).putLong(millis).putShort((short) 480).putInt(nanos);
        bb.flip();

        Object v = Protocol.decodeValue(bb);
        check(v instanceof DateTimeValue, "DATETIME decodes to DateTimeValue");
        DateTimeValue d = (DateTimeValue) v;
        check(d.ts.getTime() == millis, "millis preserved (setNanos must not zero ms)");
        check(d.ts.getNanos() == nanos, "full sub-second nanos preserved");
        check(d.offsetMinutes == 480, "tz offset preserved");

        if (fails > 0) { System.exit(1); }
        System.out.println("ProtocolTest OK");
    }
}
