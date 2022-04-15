package com.cgzd.common.account.vo.kts.user;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * VO类
 * </p>
 *
 * @author haoran.wu
 * @since 2022-03-17
 */
@Data
@Accessors(chain = true)
public class KtsUserClocksVo {
    private static final long serialVersionUID = 1L;

    private List<KtsUserClocksItemVo> clocks;

    private List<User> topUsers;

    @Data
    public static class User {

        private Integer uuid;

        private String avatar;

    }

}
