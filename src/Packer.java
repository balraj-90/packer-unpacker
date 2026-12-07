/*
 * Project : Packer and Unpacker
 * File    : Packer.java
 * Author  : Balraj Jagtap
 * Purpose : Packs .txt files from a folder into one archive, XOR-obfuscated
 */
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Scanner;

class PackerLogic {
    private static final int HEADER_SIZE = 100;
    private static final byte KEY = 0x11;

    public void packFiles(String folderName, String packName) throws IOException {
        File folder = new File(folderName);
        if (!folder.isDirectory()) {
            System.out.println("There is no such folder");
            return;
        }

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.out.println("No .txt files found");
            return;
        }

        byte[] buffer = new byte[4096];
        int packed = 0;

        try (FileOutputStream out = new FileOutputStream(packName)) {
            for (File f : files) {
                if (!f.isFile()) continue;

                // Header format: <name>|<size>, padded with spaces to 100 bytes
                byte[] hb = (f.getName() + "|" + f.length()).getBytes(StandardCharsets.UTF_8);
                if (hb.length > HEADER_SIZE) {
                    System.out.println("Skipping (name too long): " + f.getName());
                    continue;
                }
                byte[] header = new byte[HEADER_SIZE];
                Arrays.fill(header, (byte) ' ');
                System.arraycopy(hb, 0, header, 0, hb.length);
                out.write(header);

                try (FileInputStream in = new FileInputStream(f)) {
                    int n;
                    while ((n = in.read(buffer)) != -1) {
                        for (int i = 0; i < n; i++) buffer[i] ^= KEY;
                        out.write(buffer, 0, n);
                    }
                }
                System.out.println("Packed: " + f.getName() + " (" + f.length() + " bytes)");
                packed++;
            }
        }
        System.out.println("Packing complete: " + packed + " file(s) -> " + packName);
    }
}

public class Packer {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter folder name: ");
        String folder = sc.nextLine();
        System.out.print("Enter packed file name: ");
        String pack = sc.nextLine();
        new PackerLogic().packFiles(folder, pack);
    }
}
