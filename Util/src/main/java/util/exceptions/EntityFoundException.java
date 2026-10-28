package util.exceptions;

public class EntityFoundException extends RuntimeException {

	public EntityFoundException() {
			
		}
	
	public EntityFoundException(String message) {
		super(fineTuneMessage(message));
	}
	
	private static String fineTuneMessage(String message) {
		String[] decomposedMessage = message.split("\"");
		return decomposedMessage[1];
	}
}
