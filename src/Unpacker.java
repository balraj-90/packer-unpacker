/*
 * Project : Packer and Unpacker
 * File    : Unpacker.java
 * Author  : Balraj Jagtap
 * Purpose : Restores files from a packed archive created by Packer
 */
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

class UnpackerLogic {
    private static final int HEADER_SIZE = 100;
    private static final byte KEY = 0x11;

    public void unpackFiles(String packedFileName) throws IOException {
        File packFile = new File(packedFileName);
        if (!packFile.isFile()) {
            System.out.println("Error: no such packed file");
            return;
        }

        byte[] buffer = new byte[4096];

        try (FileInputStream in = new FileInputStream(packFile)) {
            byte[] hb;
            while ((hb = in.readNBytes(HEADER_SIZE)).length > 0) {
                if (hb.length < HEADER_SIZE)
                    throw new IOException("Corrupt archive: incomplete header");

                String header = new String(hb, StandardCharsets.UTF_8).trim();
                int sep = header.lastIndexOf('|');
                if (sep < 0) throw new IOException("Corrupt archive: bad header");

                // getName() strips any path, preventing "../" path traversal
                String name = new File(header.substring(0, sep)).getName();
                long remaining = Long.parseLong(header.substring(sep + 1));

                System.out.println("Extracting: " + name + " (" + remaining + " bytes)");

                try (FileOutputStream out = new FileOutputStream(name)) {
                    while (remaining > 0) {
                        int n = in.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                        if (n == -1) throw new EOFException("Corrupt archive: unexpected end");
                        for (int i = 0; i < n; i++) buffer[i] ^= KEY;
                        out.write(buffer, 0, n);
                        remaining -= n;
                    }
                }
            }
        }
        System.out.println("Unpacking complete from " + packedFileName);
    }
}

public class Unpacker {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter packed file name: ");
        new UnpackerLogic().unpackFiles(sc.nextLine());
    }
}
