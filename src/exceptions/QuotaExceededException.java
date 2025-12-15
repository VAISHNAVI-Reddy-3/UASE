
package exceptions;

public class QuotaExceededException extends Exception {
    public QuotaExceededException(String msg){
        super(msg);
    }
}