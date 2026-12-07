# Packer & Unpacker (Java)

A command-line tool that bundles multiple `.txt` files into a single archive with XOR obfuscation, and restores them later. Think of it as a tiny ZIP-like tool without compression.

![Java](https://img.shields.io/badge/Java-11%2B-orange) ![License](https://img.shields.io/badge/License-MIT-blue)

## Features

- Packs all `.txt` files from a folder into one packed file
- Stores each file's name and size in a fixed 100-byte header
- XOR-obfuscates file contents with a one-byte key
- Streams data through a 4 KB buffer, so memory use stays constant for any file size
- Supports file names containing spaces
- Detects corrupt or truncated archives
- Prevents path traversal when extracting

## Project structure

```
packer-unpacker/
├── src/
│   ├── Packer.java        # Packs a folder into one archive
│   └── Unpacker.java      # Restores files from an archive
├── sample/                # Example .txt files to try it with
│   ├── A.txt
│   ├── B.txt
│   └── my notes.txt
├── docs/
│   └── Packer_Unpacker_Documentation.pdf
├── .gitignore
├── LICENSE
└── README.md
```

## Requirements

- JDK 11 or newer (`java -version` to check)

## How to run

```bash
# 1. Compile
javac -d out src/Packer.java src/Unpacker.java

# 2. Pack the sample folder
java -cp out Packer
#   Enter folder name: sample
#   Enter packed file name: data.pack

# 3. Unpack into a separate empty folder
mkdir restored && cd restored
java -cp ../out Unpacker
#   Enter packed file name: ../data.pack
```

The Unpacker writes files into the folder you run it from, so run it from an empty folder as shown.

## Archive format

```
[HEADER 100 bytes][DATA of file 1][HEADER 100 bytes][DATA of file 2] ...
```

The header is `name|size` padded with spaces to exactly 100 bytes (UTF-8). The data that follows is XOR'd with the key `0x11`. Because every header has the same length, the unpacker always knows how many bytes to read next.

## Sample output

Packing `A.txt` (ten `A` characters) and `B.txt` (twenty `B` characters) produces:

```
A.txt|10<spaces to 100 bytes>PPPPPPPPPPB.txt|20<spaces to 100 bytes>SSSSSSSSSSSSSSSSSSSS
```

`A` is `0x41` and `0x41 ^ 0x11 = 0x50`, which is `P`. The same operation reverses it, since `(x ^ key) ^ key = x`.

## Security note

XOR with a single-byte key is **obfuscation, not encryption**. It is easily broken (for example by a known-plaintext attack). This project is for learning file I/O and binary formats, not for protecting sensitive data.

## Future improvements

- [ ] Replace XOR with AES-GCM (`javax.crypto`) using a password-derived key
- [ ] Support all file types and sub-folders
- [ ] Command-line arguments instead of prompts
- [ ] Per-file checksums for integrity
- [ ] Unit tests (JUnit)

## Documentation

Full project documentation (design, code walkthrough, testing) is in [`docs/Packer_Unpacker_Documentation.pdf`](docs/Packer_Unpacker_Documentation.pdf).

## Author

**Balraj Jagtap**

## License

Released under the [MIT License](LICENSE).
