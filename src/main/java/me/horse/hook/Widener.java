package me.horse.hook;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.instrument.ClassFileTransformer;
import java.nio.charset.StandardCharsets;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// opens up the game members our code touches and adds the extra fields, straight on the class bytes
public final class Widener implements ClassFileTransformer {
    private static final int PUBLIC = 0x1, PRIVATE = 0x2, PROTECTED = 0x4, STATIC = 0x8, FINAL = 0x10;

    private final Map<String, Entry> entries = new HashMap<>();

    // nested classes can end up on a different loader than this one, so everything they touch is public
    public static final class Entry {
        public boolean cls;
        public final List<String> fields = new ArrayList<>();
        public final List<String> methods = new ArrayList<>();
        public final List<String[]> added = new ArrayList<>();
    }

    public Widener(InputStream in) throws IOException {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] p = line.trim().split(" ");
                if (p.length < 2) continue;
                Entry e = entries.computeIfAbsent(p[1], k -> new Entry());
                switch (p[0]) {
                    case "c": e.cls = true; break;
                    case "f": e.fields.add(p[2] + " " + p[3]); break;
                    case "m": e.methods.add(p[2] + " " + p[3]); break;
                    case "a": e.added.add(new String[]{p[2], p[3]}); break;
                }
            }
        }
    }

    @Override
    public byte[] transform(ClassLoader loader, String name, Class<?> redefined, ProtectionDomain domain, byte[] bytes) {
        if (name == null || bytes == null) return null;
        Entry e = entries.get(name);
        if (e == null) return null;
        try {
            return patch(bytes, e);
        } catch (Throwable t) {
            System.err.println("[Tree] widener failed on " + name + ": " + t);
            return null;
        }
    }

    private static int open(int acc) {
        return (acc & ~(PRIVATE | PROTECTED)) | PUBLIC;
    }

    private byte[] patch(byte[] in, Entry e) throws IOException {
        byte[] b = in.clone();
        Reader r = new Reader(b);
        r.pos = 8;
        int cpCount = r.u2();
        String[] utf = new String[cpCount];
        for (int i = 1; i < cpCount; i++) {
            int tag = r.u1();
            switch (tag) {
                case 1: { int len = r.u2(); utf[i] = new String(b, r.pos, len, StandardCharsets.UTF_8); r.pos += len; break; }
                case 7: case 8: case 16: case 19: case 20: r.pos += 2; break;
                case 15: r.pos += 3; break;
                case 3: case 4: case 9: case 10: case 11: case 12: case 17: case 18: r.pos += 4; break;
                case 5: case 6: r.pos += 8; i++; break;
                default: throw new IOException("bad constant tag " + tag);
            }
        }
        int cpEnd = r.pos;
        int accessPos = cpEnd;
        if (e.cls) r.set(accessPos, open(r.at(accessPos)));
        r.pos += 6;
        int interfaces = r.u2();
        r.pos += interfaces * 2;
        int fieldsCountPos = r.pos;
        int fieldCount = r.u2();
        for (int i = 0; i < fieldCount; i++) {
            int acc = r.pos;
            r.pos += 2;
            String key = utf[r.u2()] + " " + utf[r.u2()];
            if (e.fields.contains(key)) {
                int a = open(r.at(acc));
                if ((a & STATIC) == 0) a &= ~FINAL;
                r.set(acc, a);
            }
            skipAttributes(r);
        }
        int fieldsEnd = r.pos;
        int methodCount = r.u2();
        for (int i = 0; i < methodCount; i++) {
            int acc = r.pos;
            r.pos += 2;
            String key = utf[r.u2()] + " " + utf[r.u2()];
            if (e.methods.contains(key)) r.set(acc, open(r.at(acc)));
            skipAttributes(r);
        }
        if (e.added.isEmpty()) return b;

        ByteArrayOutputStream bos = new ByteArrayOutputStream(b.length + 64 * e.added.size());
        DataOutputStream out = new DataOutputStream(bos);
        int extra = e.added.size() * 2;
        out.write(b, 0, 8);
        out.writeShort(cpCount + extra);
        out.write(b, 10, cpEnd - 10);
        int next = cpCount;
        int[] idx = new int[extra];
        for (int i = 0; i < e.added.size(); i++) {
            for (int k = 0; k < 2; k++) {
                out.writeByte(1);
                out.writeUTF(e.added.get(i)[k]);
                idx[i * 2 + k] = next++;
            }
        }
        out.write(b, cpEnd, fieldsCountPos - cpEnd);
        out.writeShort(fieldCount + e.added.size());
        out.write(b, fieldsCountPos + 2, fieldsEnd - fieldsCountPos - 2);
        for (int i = 0; i < e.added.size(); i++) {
            out.writeShort(PUBLIC);
            out.writeShort(idx[i * 2]);
            out.writeShort(idx[i * 2 + 1]);
            out.writeShort(0);
        }
        out.write(b, fieldsEnd, b.length - fieldsEnd);
        out.flush();
        return bos.toByteArray();
    }

    private static void skipAttributes(Reader r) {
        int n = r.u2();
        for (int i = 0; i < n; i++) {
            r.pos += 2;
            int len = r.u4();
            r.pos += len;
        }
    }

    public static final class Reader {
        public final byte[] b;
        public int pos;

        public Reader(byte[] b) {
            this.b = b;
        }

        public int u1() {
            return b[pos++] & 0xFF;
        }

        public int u2() {
            int v = at(pos);
            pos += 2;
            return v;
        }

        public int u4() {
            int v = (b[pos] & 0xFF) << 24 | (b[pos + 1] & 0xFF) << 16 | (b[pos + 2] & 0xFF) << 8 | b[pos + 3] & 0xFF;
            pos += 4;
            return v;
        }

        public int at(int p) {
            return (b[p] & 0xFF) << 8 | b[p + 1] & 0xFF;
        }

        public void set(int p, int v) {
            b[p] = (byte) (v >> 8);
            b[p + 1] = (byte) v;
        }
    }
}
