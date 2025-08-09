/**
 * Although this class has a history of several years,
 * it is starting from a blank-slate, new and clean implementation
 * as of Fall 2018.
 * <P>
 * Changes include relying solely on a tree for header information
 * and including debug and bits read/written information
 * 
 * @author Ow	en Astrachan
 *
 * Revise
 */

import java.util.*;

public class HuffProcessor {

	public static final int BITS_PER_WORD = 8;
	public static final int BITS_PER_INT = 32;
	public static final int ALPH_SIZE = (1 << BITS_PER_WORD); 
	public static final int PSEUDO_EOF = ALPH_SIZE;
	public static final int HUFF_NUMBER = 0xface8200;
	public static final int HUFF_TREE  = HUFF_NUMBER | 1;

	private boolean myDebugging = true;

	public HuffProcessor() {
		this(true);
	}
	public HuffProcessor(boolean debug) {
		myDebugging = debug;
	}
	
	public void compress(BitInputStream in, BitOutputStream out)
	{
		int[] c = new int[ALPH_SIZE + 1];
		int b = in.readBits(BITS_PER_WORD);
		while (b != -1) {
			c[b]++;
			b = in.readBits(BITS_PER_WORD);
		}
		c[PSEUDO_EOF] = 1;

		PriorityQueue<HuffNode> pr = new PriorityQueue<>();	
		for (int i = 0; i < c.length; i++) {
			if (c[i] > 0)
				pr.add(new HuffNode(i, c[i], null, null));
		}

		while (pr.size() > 1) { 
			HuffNode l = pr.remove();
			HuffNode r = pr.remove();
			HuffNode newTree = new HuffNode(0, l.myWeight + r.myWeight, l, r);
			pr.add(newTree);
		}

		HuffNode node = pr.remove();

		String[] codings = new String[ALPH_SIZE + 1];
		makeCodingsFromTree(node, codings, "");

		out.writeBits(BITS_PER_INT, HUFF_TREE);
		writeHeader(node, out);
		
		in.reset();
		while (true) {
			int newbits = in.readBits(BITS_PER_WORD);
			if (newbits == -1){
				break;
			} 
			String code = codings[newbits];
			if (code != null)
				out.writeBits(code.length(), Integer.parseInt(code, 2));
		}
		String pseudo = codings[PSEUDO_EOF]; 
		out.writeBits(pseudo.length(), Integer.parseInt(pseudo, 2)); 
		out.close();
	}

	private void makeCodingsFromTree(HuffNode node, String[] encodings, String g){
		if (node.myRight == null && node.myLeft == null) {
			encodings[node.myValue] = g; 
			return;
		}
		makeCodingsFromTree(node.myLeft, encodings, g + "0");
		makeCodingsFromTree(node.myRight, encodings, g + "1");
	}


	private void writeHeader(HuffNode node, BitOutputStream out) {
		if (node.myRight != null || node.myLeft != null) {
			out.writeBits(1, 0);
			writeHeader(node.myLeft, out);
			writeHeader(node.myRight, out);
		}
		else {
			out.writeBits(1, 1); 
			out.writeBits(BITS_PER_WORD + 1, node.myValue);
		}
	}
	public void decompress(BitInputStream in, BitOutputStream out){
		int b = in.readBits(BITS_PER_INT);
		if (b == -1){
			throw new HuffException("illegal header starts with " + b);
		}
		
		if (b != HUFF_TREE){
			throw new HuffException("illegal header starts with " + b);
		}

		HuffNode head = readTree(in);
		HuffNode tracker = head;

		while (true){
			int newbits = in.readBits(1);

			if (newbits == -1){
				throw new HuffException("reading bits has failed");
			}
			else { 
				if (newbits == 0){
					tracker = tracker.myLeft;
				}
				else{
					tracker = tracker.myRight;
				}
				if (tracker.myRight == null && tracker.myLeft == null) { 
					if (tracker.myValue == PSEUDO_EOF){
						break;
					}
					else { 
						out.writeBits(BITS_PER_WORD, tracker.myValue);
						tracker = head;
					}
				}
			}
		}
		out.close();
	}

	private HuffNode readTree(BitInputStream in) 
	{
		int bits = in.readBits(1);
		if (bits == -1) throw new HuffException("reading bits has failed");
		if (bits == 0) { 
			HuffNode l = readTree(in);
			HuffNode r = readTree(in);
			return new HuffNode(0, 0, l, r);
		}
		else {
			return new HuffNode((in.readBits(1 + BITS_PER_WORD)), 0, null, null);
		}
	}
}