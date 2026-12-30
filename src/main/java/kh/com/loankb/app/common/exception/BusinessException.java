package kh.com.loankb.app.common.exception;

public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String treatCode;
    private final String customMsg;

    public BusinessException(String errorCode, String treatCode) {
        this(errorCode, treatCode, (String) null);
    }

    public BusinessException(String errorCode, String treatCode, String customMsg) {
        super(customMsg != null ? customMsg : errorCode);
        this.errorCode = errorCode;
        this.treatCode = treatCode;
        this.customMsg = customMsg;
    }

    public BusinessException(String errorCode, String treatCode, Throwable cause) {
        this(errorCode, treatCode, null, cause);
    }

    public BusinessException(String errorCode, String treatCode, String customMsg, Throwable cause) {
        super(customMsg != null ? customMsg : errorCode, cause);
        this.errorCode = errorCode;
        this.treatCode = treatCode;
        this.customMsg = customMsg;
    }

    public String getErrorCode() {
        return this.errorCode;
    }

    public String getTreatCode() {
        return this.treatCode;
    }

    public String getCustomMsg() {
        return this.customMsg;
    }
}
