package utils;

public class Sleep {

	public static void ms( int ms ) {
		try {
			System.out.println("sple");
			Thread.sleep( ms );
		} catch (InterruptedException e) {}
	}
}
