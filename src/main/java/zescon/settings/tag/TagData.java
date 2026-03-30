package main.java.zescon.settings.tag;

import java.util.ArrayList;
import java.util.List;

import main.java.zescon.exception.OctaneSdkException;

public class TagData {
	private List<Integer> data = new ArrayList<>();

	public static TagData fromWordList(List<Integer> data) throws OctaneSdkException {
		if (null == data) {
			throw new OctaneSdkException("Conversion failed. The word list cannot be null.");
		}
		if (0 == data.size()) {
			throw new OctaneSdkException("Conversion failed. The word list cannot be empty.");
		}

		TagData td = new TagData();
		td.data = data;
		return td;
	}

	public static TagData fromByteArray(byte[] data) throws OctaneSdkException {
		if (null == data) {
			throw new OctaneSdkException("Conversion failed. The byte array cannot be null.");
		}

		return fromByteList(byteArrayToWrapperList(data));
	}

	public static TagData fromWordArray(int[] data) throws OctaneSdkException {
		if (null == data) {
			throw new OctaneSdkException("Conversion failed. The word array cannot be null.");
		}

		return fromWordList(intArrayToWrapperList(data));
	}

	public static TagData fromWord(int data) throws OctaneSdkException {
		List<Integer> wordList = new ArrayList<>();
		wordList.add(Integer.valueOf(data));
		return fromWordList(wordList);
	}

	public static TagData fromByteList(List<Byte> data) throws OctaneSdkException {
		if (null == data) {
			throw new OctaneSdkException("Conversion Failed. The byte list cannot be null.");
		}
		if (0 == data.size()) {
			throw new OctaneSdkException("Conversion Failed. The byte list cannot be empty.");
		}

		TagData td = new TagData();
		int word = 0;
		int ptr = 0;
		int ByteOffset = 0;

		if (0 != data.size() % 2) {
			ByteOffset = 1;
		}

		while (ptr < data.size()) {

			if (0 == ByteOffset) {

				word = ((Byte) data.get(ptr)).byteValue();
				ByteOffset = 1;

			} else {

				word <<= 8;
				word |= ((Byte) data.get(ptr)).byteValue();
				td.data.add(Integer.valueOf(word));
				ByteOffset = 0;
			}

			ptr++;
		}

		return td;
	}

	public static TagData fromHexString(String hex) throws OctaneSdkException {
		if (null == hex) {
			throw new OctaneSdkException("Conversion failed. The hex string cannot be null.");
		}

		String pattern = "[-\\s]";
		hex = hex.replaceAll(pattern, "");

		if (hex.length() > 0) {
			pattern = "[0-9a-fA-F -]";

			if (0 != hex.replaceAll(pattern, "").length()) {
				throw new OctaneSdkException(
						"Conversion failed. Hex string contains invalid characters. (" + hex + ")");
			}

			while (hex.length() % 4 != 0) {
				hex = hex + "0";
			}

			TagData td = new TagData();
			int ptr = 0;

			while (ptr < hex.length()) {
				String word = hex.substring(ptr, ptr + 4);

				int parsedWord = Integer.parseInt(word, 16);
				td.data.add(Integer.valueOf(parsedWord));

				ptr += 4;
			}

			return td;
		}
		return new TagData();
	}

	public static TagData fromDoubleWord(long data) throws OctaneSdkException {
		List<Byte> b = new ArrayList<>();

		for (int i = 0; i < 4; i++) {
			b.add(0, Byte.valueOf((byte) (int) (data & 0xFFL)));
			data >>= 8L;
		}

		return fromByteList(b);
	}

	private static List<Byte> byteArrayToWrapperList(byte[] byteArray) {
		List<Byte> list = new ArrayList<>();
		for (byte b : byteArray) {
			list.add(Byte.valueOf(b));
		}
		return list;
	}

	private static List<Integer> intArrayToWrapperList(int[] intArray) {
		List<Integer> list = new ArrayList<>();
		for (int s : intArray) {
			list.add(Integer.valueOf(s));
		}
		return list;
	}

	public int getCountBytes() {
		return this.data.size() * 2;
	}

	public List<Integer> toWordList() {
		return this.data;
	}

	public String toHexWordString() {
		String result = "";

		for (Integer word : this.data) {
			String hexString = String.format("%04X", new Object[] { word });

			if (hexString.length() > 4) {
				hexString = hexString.substring(hexString.length() - 4);
			}
			result = result + hexString + " ";
		}

		result = result.trim();
		return result;
	}

	public String toHexString() {
		return toHexWordString().replace(" ", "");
	}

	public String toString() {
		return toHexWordString();
	}

	public long toDoubleWord() throws OctaneSdkException {
		long result = 0L;

		if (this.data.size() == 0) {
			result = 0L;

		} else if (this.data.size() == 1) {
			result = ((Integer) this.data.get(0)).intValue();

		} else if (this.data.size() == 2) {
			result = ((Integer) this.data.get(0)).intValue();
			result <<= 16L;
			result |= ((Integer) this.data.get(1)).intValue();
		} else {
			throw new OctaneSdkException("Conversion failed. Data array should only contain up to 32-bits of data.");
		}

		return result;
	}
}