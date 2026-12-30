package kh.com.loankb.app.common.exception;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import jakarta.servlet.http.HttpServletRequest;

import kh.com.loankb.app.common.dto.ResultPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler implements ResponseBodyAdvice<Object> {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final CommonService commonService;

    public GlobalExceptionHandler(CommonService commonService) {
        this.commonService = commonService;
    }

    /** Business exception handler (DB message lookup). */
    @ExceptionHandler(BusinessException.class)
    public ResultPayload handleBusinessException(HttpServletRequest request, BusinessException e) {
        log.error("BusinessException", e);
        return getBusinessException(request, e);
    }

    /** External/API business exception handler. */
    @ExceptionHandler(BusinessAPIException.class)
    public ResultPayload handleBusinessApiException(HttpServletRequest request, BusinessAPIException e) {
        log.error("BusinessAPIException", e);
        return getBusinessAPIException(request, e);
    }

    /** File upload size limit handler. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResultPayload handleMaxUploadSizeExceeded(HttpServletRequest request, MaxUploadSizeExceededException e) {
        log.warn("MaxUploadSizeExceededException: {}", e.getMessage());
        ResultPayload rPayload = new ResultPayload();
        rPayload.setResultCd(Constants.DEFAULT_ERROR_CODE);
        rPayload.setResultData(ResponseErrorMessageDTO.builder()
                .errorMsg("Maximum upload size exceeded! Please upload a file under 20MB.")
                .exceptionTrace(getPrintStackTrace(e))
                .build());
        return rPayload;
    }

    /** Fallback system exception handler. */
    @ExceptionHandler(Exception.class)
    public ResultPayload handleUnknownException(HttpServletRequest request, Exception e) {
        log.error("handleUnknownException", e);
        ResultPayload rPayload = new ResultPayload();
        rPayload.setResultCd(Constants.DEFAULT_ERROR_CODE);
        rPayload.setResultData(ResponseErrorMessageDTO.builder()
                .errorMsg("An error occurred during the transaction. Please check the transaction status and try again.")
                .exceptionTrace(getPrintStackTrace(e))
                .build());
        return rPayload;
    }

    private ResultPayload getBusinessAPIException(HttpServletRequest request, BusinessAPIException e) {
        log.debug("getBusinessAPIException {}", request);
        ResultPayload rPayload = new ResultPayload();
        rPayload.setResultCd(e.getMessageCode());
        rPayload.setResultData(ResponseErrorMessageDTO.builder()
                .errorMsg(e.getErrorMessage())
                .errChnlDstcd(e.getChnlDstcd())
                .exceptionTrace(getPrintStackTrace(e))
                .build());
        return rPayload;
    }

    private ResultPayload getBusinessException(HttpServletRequest request, BusinessException e) {
        log.debug("getBusinessException {}", request);
        ResultPayload rPayload = new ResultPayload();

        Object langAttr = request != null ? request.getAttribute("langDstcd") : null;
        Map<String, Object> param = new HashMap<>();
        param.put("langDstcd", langAttr != null ? langAttr.toString() : "");

        List<String> codes = Stream.of(e.getErrorCode(), e.getTreatCode())
                .filter(Objects::nonNull)
                .toList();
        param.put("list", codes);

        List<ErrorMessageDTO> result = e.getErrorCode() == null || codes.isEmpty()
                ? null
                : commonService.selectErrorCodeList(param);

        String customMsg = e.getCustomMsg() == null ? "" : e.getCustomMsg();
        if (result == null || result.isEmpty()) {
            rPayload.setResultCd(Constants.DEFAULT_ERROR_CODE);
            rPayload.setResultData(ResponseErrorMessageDTO.builder()
                    .errorMsg("The Error Code is not defined")
                    .exceptionTrace(getPrintStackTrace(e))
                    .errChnlDstcd(Constants.INNER)
                    .treatCd(Constants.DEFAULT_TREAT_CODE)
                    .customMsg(customMsg)
                    .treatMsg("Please register the error code on this page.")
                    .build());
        } else {
            List<ErrorMessageDTO> treatCd = result.stream()
                    .filter(p -> "T".equals(p.getMsgKndCdNo()))
                    .toList();
            List<ErrorMessageDTO> errorCd = result.stream()
                    .filter(p -> !"T".equals(p.getMsgKndCdNo()))
                    .toList();

            rPayload.setResultCd(e.getErrorCode());
            rPayload.setResultData(ResponseErrorMessageDTO.builder()
                    .errorMsg(!errorCd.isEmpty() ? errorCd.get(0).getOutptCtnt1() : "The Error Code is not defined")
                    .errChnlDstcd(!errorCd.isEmpty() ? errorCd.get(0).getChnlDstcd() : Constants.INNER)
                    .exceptionTrace(getPrintStackTrace(e))
                    .treatCd(e.getTreatCode())
                    .treatMsg(!treatCd.isEmpty() ? treatCd.get(0).getOutptCtnt1() : "")
                    .customMsg(customMsg)
                    .build());
        }

        return rPayload;
    }

    private String getPrintStackTrace(Throwable e) {
        StringWriter errors = new StringWriter();
        e.printStackTrace(new PrintWriter(errors));
        return errors.toString();
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request,
            ServerHttpResponse response) {
        if (!(body instanceof ResultPayload rPayload)
                || !(request instanceof ServletServerHttpRequest servletRequest)) {
            return body;
        }

        Object uuidAttr = servletRequest.getServletRequest().getAttribute("UUID");
        if (uuidAttr == null) {
            return body;
        }

        String uuid = uuidAttr.toString();
        Object data = rPayload.getResultData();
        if (data instanceof Map<?, ?> originalMap) {
            Map<Object, Object> enriched = new LinkedHashMap<>(originalMap);
            enriched.put("uuid", uuid);
            rPayload.setResultData(enriched);
        } else if (data instanceof ResponseErrorMessageDTO rDto) {
            rDto.setUuid(uuid);
            rPayload.setResultData(rDto);
        }

        return rPayload;
    }
}
