package com.cgzd.domain.account.controller.kts.backend.user;

import com.cgzd.domain.account.service.kts.backend.user.BackendTeacherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dlkang
 * @create 2022/3/2 18:29
 * @description
 */
@RestController
@Slf4j
@RequestMapping( "/account/kts/backend/user/teacher")
public class TeacherBackendController {

    @Autowired
    private BackendTeacherService backendTeacherService;
}
