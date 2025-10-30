package cryptoCode;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Base {

	public static void main(String[] args) {

		long p = 32933; //randomNumberGenerator(true).longValue(); // 32933
		long q = 47497;//randomNumberGenerator(true).longValue(); // 47497

		System.out.println("p value " + p);
		
		System.out.println("q value " + q);

		long Public_Value_N = p * q; // 3135467208
		System.out.println("n value " + Public_Value_N);

		long phi_n = (p - 1) * (q - 1); // 3135467208
		System.out.println("phi_n value " + phi_n);

		long publicKeyE_value = 1501627009;//findEvalue(phi_n);
//				long e = 37631;

		System.out.println("value of publicKey E " + publicKeyE_value);

		BigInteger privateKeyD = privateKeyD(BigInteger.valueOf(37631), BigInteger.valueOf(publicKeyE_value));

		System.out.println("privateKeyD: " + privateKeyD);

		System.out.println("select 1 for encryption");
		System.out.println("select 2 for decryption");
		System.out.println("select 3 for signature");
		System.out.println("select 4 for verifying signature");
		Scanner sc = new Scanner(System.in);
		int i = sc.nextInt();

		if (i == 1) {
			System.out.println("Encryption");
			BigInteger publicKeyN = new BigInteger("1588081533"); // Partner Public Key N
			BigInteger publicKeyE = new BigInteger("602131583"); // Partner Public Key E
			String message = "Bonjour Shalom";
			initEncryption(publicKeyN, publicKeyE, message);
		} else if (i == 2) {
			System.out.println("Decryption");
			BigInteger publicKeyNPhi = new BigInteger("1588001520");
			BigInteger publicKeyN = new BigInteger("1588081533");
			String mgs = "[982536722,104955595,611807704,141155550,243816712]";
			BigInteger privateKey = privateKeyD(BigInteger.valueOf(445560541), publicKeyNPhi);
			int flag = 0;
			initDecryption(publicKeyN, mgs, privateKey, flag);
		} else if (i == 3) {
			System.out.println("Signing my name");
			BigInteger publicKeyNPhi = new BigInteger("3135467208");
			BigInteger publicKeyN = new BigInteger("3135580163");
			BigInteger privateKey = privateKeyD(BigInteger.valueOf(37631), publicKeyNPhi);
			String mgs = "Teja Sirigidi";
			initEncryption(publicKeyN, privateKey, mgs);
			signature();
		} else if (i == 4) {
			String mgs = "[15657957,16162099,34709898,18384560]";
			BigInteger publicKeyN = new BigInteger("91847489");
			BigInteger publicKeyE = new BigInteger("86293"); // Partner Public Key E
			System.out.println("verifying the signature");
			int flag = 1;
			initDecryption(publicKeyN, mgs, publicKeyE, flag);
		}
	}

	public static void signature() {
		BigInteger publicKeyNPhi = new BigInteger("3135467208");
		BigInteger publicKeyN = new BigInteger("3135580163");
		BigInteger privateKeyD = privateKeyD(BigInteger.valueOf(37631), publicKeyNPhi);
		String mgs = "Teja Sirigidi";

		initEncryption(publicKeyN, privateKeyD, mgs);

	}

	public static void initEncryption(BigInteger publicKeyN, BigInteger publicKeyE, String message) {
		List<String> List1 = new ArrayList<>();
		List<String> messages = new ArrayList<>();
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < message.length(); i += 3) {
			if (message.length() - i > 3) {
				String substring = message.substring(i, i + 3);
				List1.add(substring);
			} else {
				String substring = message.substring(i);
				List1.add(substring);
			}
		}
		System.out.println(List1);
		for (String x : List1) {
			String messageChunk = Encryption(x, publicKeyN, publicKeyE);
			messages.add(messageChunk);
		}
		for (String i : messages) {
			sb.append(i).append(",");
		}
		sb.deleteCharAt(sb.length() - 1);
		System.out.println("[" + sb.toString() + "]");
	}

	public static String Encryption(String str, BigInteger N, BigInteger e) {
		StringBuilder sb = new StringBuilder();
		for (char c : str.toCharArray()) {
			int ascii = (int) c;
			String hexString = Integer.toHexString(ascii);
			sb.append(hexString);
		}
		System.out.println(sb);
		BigInteger value = new BigInteger(sb.toString(), 16);
		System.out.println("value" + value);
		BigInteger enc_message = Squareandmultiply(value, e, N); 
		return enc_message.toString();
	}

	public static BigInteger Squareandmultiply(BigInteger value, BigInteger e, BigInteger N) {
		BigInteger result = BigInteger.ONE;
		BigInteger base = value.mod(N);
		while (e.compareTo(BigInteger.ZERO) == 1) {
			if ((e.mod(BigInteger.TWO)).equals(BigInteger.ONE)) {
				result = result.multiply(base).mod(N);
			}
			base = base.multiply(base).mod(N);
			e = e.divide(BigInteger.TWO);
		}
		return result;
	}

	public static void initDecryption(BigInteger publicKeyN, String message, BigInteger privateKeyD, int flag) {
		message = message.replace("[", "");
		message = message.replace("]", "");
		String[] chunk_values = message.split(",");
		StringBuilder sb = new StringBuilder();
		int[] messages = new int[chunk_values.length];
		for (int i = 0; i < chunk_values.length; i++) {
			BigInteger chunk = new BigInteger(chunk_values[i]);
			String messageChunk = mgs_Decryption(chunk, privateKeyD, publicKeyN);
			sb.append(messageChunk);
		}
		String result = sb.toString();
		System.out.println(result);
		if (flag == 1) {
			if (result.equals("Mehran Mujib")) {
				System.out.println("True");
			}
		}
	}

	public static String mgs_Decryption(BigInteger chunks, BigInteger Decry_key, BigInteger N_public) {
		StringBuilder sb = new StringBuilder();
		BigInteger decryptedMessage = Squareandmultiply(chunks, Decry_key, N_public);
		String hexString = decryptedMessage.toString(16);
		sb.append(hexString);
		String bytesString = sb.toString();
		byte[] bytes = new BigInteger(bytesString, 16).toByteArray();
		String dec_message = new String(bytes);
		return dec_message;
	}

	public static BigInteger privateKeyD(BigInteger a, BigInteger b) {
		BigInteger[] result = extendedGCD(a, b);
		BigInteger d = result[1];
		if (d.compareTo(BigInteger.ZERO) < 0) {
			d = d.add(b);
		}
		return d;
	}

	public static BigInteger[] extendedGCD(BigInteger p, BigInteger q) {
		BigInteger[] val = new BigInteger[3];

		if (q.equals(BigInteger.ZERO)) {
			val[0] = p;
			val[1] = BigInteger.ONE;
			val[2] = BigInteger.ZERO;
		} else {
			BigInteger[] val2 = extendedGCD(q, p.mod(q));
			val[0] = val2[0];
			val[1] = val2[2];
			val[2] = val2[1].subtract(p.divide(q).multiply(val2[2]));
		}

		return val;
	}

	public static BigInteger randomNumberGenerator(Boolean key) {
		Random random = new Random();
		BigInteger rand;
		do {
			rand = new BigInteger(16, random);
		} while (!checkPrime(rand.intValue()));

		return rand;

	}

	public static long findEvalue(long phi_n) {
		Random rand = new Random();
		BigInteger E;
		do {
			E = new BigInteger(16, rand);
		} while (BigInteger.valueOf(phi_n).compareTo(E) < 0 || !findGCD(phi_n, E.longValue()));
		return E.longValue();
	}

	public static boolean checkPrime(long rand) {
		for (int i = 2; i < rand / 2; i++)
			if (rand % i == 0)
				return false;

		return true;
	}

	public static boolean findGCD(long phi_n, long l) {
		int gcd = 1;
		for (int i = 1; i <= phi_n && i <= l; i++) {
			if (phi_n % i == 0 && l % i == 0)
				gcd = i;
		}
		if (gcd == 1)
			return true;

		return false;
	}


}
