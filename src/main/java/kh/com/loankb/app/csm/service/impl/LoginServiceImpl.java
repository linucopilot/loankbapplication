package kh.com.loankb.app.csm.service.impl;

import org.springframework.stereotype.Service;

import kh.com.loankb.app.csm.service.LoginService;

@Service
public class LoginServiceImpl implements LoginService {
    public Map<String, Object> actionLoginForIdPw(HttpServletRequest request, Map<String, Object> param) {
        
        return "Wellcome to Login Service!!!!";
    }

    public Map<String, Object> selectListUser(Map<String, Object> param) {
        
        return null;
    }
}