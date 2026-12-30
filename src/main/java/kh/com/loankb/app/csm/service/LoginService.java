package kh.com.loankb.app.csm.service;

public interface LoginService {
    public Map<String, Object> actionLoginForIdPw(HttpServletRequest request, Map<String, Object> param);

    public Map<String, Object> selectListUser(Map<String, Object> param);
}