package kh.com.loankb.app.common.exception;

public class BusinessAPIException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String messageCode;
    private final String errorMessage;
    private final String chnlDstcd;

    public BusinessAPIException(String messageCode, String errorMessage, String chnlDstcd) {
        super(errorMessage);
        this.messageCode = messageCode;
        this.errorMessage = errorMessage;
        this.chnlDstcd = chnlDstcd;
    }

    public BusinessAPIException(String messageCode, String errorMessage, String chnlDstcd, Throwable cause) {
        super(errorMessage, cause);
        this.messageCode = messageCode;
        this.errorMessage = errorMessage;
        this.chnlDstcd = chnlDstcd;
    }

    public String getMessageCode() {
        return this.messageCode;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public String getChnlDstcd() {
        return this.chnlDstcd;
    }
}
