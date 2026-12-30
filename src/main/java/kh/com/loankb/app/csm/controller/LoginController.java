package kh.com.loankb.app.csm.controller;

@RestController
public class LoginController {

	@Autowired
	LoginService loginService;
	
    @PostMapping(value = "/auth/actionLoginForIdPw")
    public ResultPayload actionLoginForIdPw (HttpServletRequest request, Map<String,Object> params){
        log.info("actionLoginForIdPw start...");
		ResultPayload rPayload = new ResultPayload();
		rPayload.setResultCd(Constants.SUCCESS_CD);
		rPayload.setResultData(loginService.actionLoginForIdPw(request, params));
		return rPayload;
    }
}