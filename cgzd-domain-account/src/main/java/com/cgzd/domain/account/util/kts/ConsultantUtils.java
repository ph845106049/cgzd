package com.cgzd.domain.account.util.kts;

import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * @author wangnan
 * @create 2022/4/6
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ConsultantUtils {
    /**
     *
     * @param realname
     * @param professionalTitleStr
     * @param summary
     * @param skillsStr
     * @param superviseDurationStr
     * @param message
     * @param source
     * @return
     */
    public static int consultantCompleteRate(final String realname ,
                                       final String professionalTitleStr,
                                       final String summary,
                                       final String skillsStr,
                                       final String superviseDurationStr,
                                       final String message,
                                       final String source) {
        float totalCount = 5f;
        int fullCount = 0;
        if (StringUtils.isNotEmpty(realname)) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(professionalTitleStr)) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(summary)) {
            fullCount++;
        }
        if (StringUtils.isNotEmpty(skillsStr)) {
            fullCount++;
        }
        if (source.equals(KtsSourceEnum.SUPERVISE.getName())) {
            //督导
            if (StringUtils.isNotEmpty(superviseDurationStr)) {
                fullCount++;
            }
        } else {
            if (StringUtils.isNotEmpty(message)) {
                fullCount++;
            }
        }
        int completeRate = (int) (fullCount / totalCount * 100);
        return completeRate;
    }
}
