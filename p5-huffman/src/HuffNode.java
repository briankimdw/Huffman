public class HuffNode implements Comparable<HuffNode> {
	public int myValue, myWeight;
	public HuffNode myLeft, myRight;

	public HuffNode(int value, int weight) {
		this(value, weight, null, null);
	}
	public HuffNode(int value, int weight, HuffNode left, HuffNode right) {
		myValue = value;
		myWeight = weight;
		myLeft = left;
		myRight = right;
	}
	@Override
	public int compareTo(HuffNode other) {
		return myWeight - other.myWeight;
	}
	@Override
	public String toString() {
		return Character.toString((char)myValue);
	}
}