## Huffman

Java implementation of Huffman coding for lossless file compression and decompression.

This project builds a variable‑length prefix code based on byte frequencies in the input, writes a compact header containing the Huffman tree, and then encodes/decodes files bit‑by‑bit. It supports any file type (text, images, etc.).

### What I implemented
- **Full compressor (`HuffProcessor.compress`)**: 
  - Count byte frequencies and include a `PSEUDO_EOF` symbol.
  - Build a Huffman tree using a `PriorityQueue` of `HuffNode` by weight.
  - Generate encodings for all symbols via a DFS over the tree.
  - Write a header: 32‑bit magic (`HUFF_TREE`) then a pre‑order tree serialization where
    - internal node → write 1 bit `0`
    - leaf node → write 1 bit `1` followed by 9 bits of symbol value (8‑bit byte or `PSEUDO_EOF`).
  - Re‑read input and write encoded bit sequences, then write the `PSEUDO_EOF` code.

- **Full decompressor (`HuffProcessor.decompress`)**:
  - Validate the 32‑bit magic header.
  - Reconstruct the Huffman tree from the pre‑order bit stream.
  - Read encoded bits one at a time, traverse the tree, emit bytes at leaves, and stop on `PSEUDO_EOF`.

- **Bit‑level I/O** with `BitInputStream` and `BitOutputStream` to efficiently read/write up to 32 bits at a time.

- **CLI entry points**:
  - `HuffMainCompress`: prompts for an input file and output location; reports bits read/written and runtime.
  - `HuffMainDecompress`: prompts for a compressed `.hf` file and writes the decompressed `.uhf` file; reports stats.

### Project structure
- `p5-huffman/src/`
  - `HuffProcessor.java`: core compression/decompression logic
  - `HuffNode.java`: tree node with value, weight, and children
  - `BitInputStream.java`, `BitOutputStream.java`: bit‑granular I/O
  - `HuffMainCompress.java`, `HuffMainDecompress.java`: runnables
  - `FileSelector.java`, `HuffException.java`: helpers
- `p5-huffman/data/`: sample inputs (text, images) and example compressed files

### How it works (protocol)
- Header starts with 32‑bit magic: `HUFF_TREE`.
- Huffman tree is serialized in pre‑order:
  - internal node → write `0`
  - leaf node → write `1` then the 9‑bit value (0–255 or `PSEUDO_EOF`)
- Encoded data follows: concatenated variable‑length codes for each original byte, ending with `PSEUDO_EOF`.

### Build and run
Requires Java (JDK 8+).

Compile:

```bash
javac -d out $(find p5-huffman/src -name "*.java")
```

Run compressor (chooses files via dialog):

```bash
java -cp out HuffMainCompress
``;

Run decompressor:

```bash
java -cp out HuffMainDecompress
```

Notes:
- Compressed files use the `.hf` extension; decompressed outputs use `.uhf`.
- The program prints bit counts and timing (ns → ms) for quick performance checks.

### Testing
- Use sample files in `p5-huffman/data/`.
- After compressing then decompressing, verify equality with `diff` on macOS/Linux:

```bash
diff original.file decompressed.file
```

### Acknowledgments
Based on the Huffman Coding assignment from Duke CompSci 201. Bit I/O utilities adapted from course infrastructure by Brian Lavallee and Owen Astrachan.


