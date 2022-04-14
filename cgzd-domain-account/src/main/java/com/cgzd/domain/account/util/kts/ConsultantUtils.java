package com.cgzd.domain.account.util.kts;

import com.alibaba.fastjson.JSONArray;
import com.cgzd.common.account.enums.kts.KtsSourceEnum;
import com.cgzd.domain.account.util.JacksonUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * @author wangnan
 * @create 2022/4/6
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ConsultantUtils {
    /**
     *
     * @param professionalTitleJsonArray 专业职称
     * @param summary  个人简介
     * @param skillsJsonArray  专业技能 对应字典表的code值
     * @param superviseDurationStr 督导信息，暂时没有用到
     * @param message  咨询寄语
     * @param naturalsJsonArray 我的资质，图片地址集合
     * @param  education 教育背景
     * @param  trainingBackgroundsJsonArray 受训背景
     * @param source
     * @return
     */
    public static int consultantCompleteRate(
                                       final String professionalTitleJsonArray,
                                       final String summary,
                                       final String skillsJsonArray,
                                       final String superviseDurationStr,
                                       final String message,
                                       final String naturalsJsonArray,
                                       final String education,
                                       final String trainingBackgroundsJsonArray,
                                       final String source) {
        float totalCount = 7f;
        int fullCount = 0;
        if (StringUtils.isNotEmpty(trainingBackgroundsJsonArray)) {
            JSONArray jsonArray = JacksonUtils.parseToJSONArray(trainingBackgroundsJsonArray);
            if (CollectionUtils.isNotEmpty(jsonArray)) {
                fullCount++;
            }
        }
        if (StringUtils.isNotEmpty(naturalsJsonArray)) {
            JSONArray jsonArray = JacksonUtils.parseToJSONArray(naturalsJsonArray);
            if (CollectionUtils.isNotEmpty(jsonArray)) {
                fullCount++;
            }
        }
        if (StringUtils.isNotEmpty(education)) {
            fullCount++;
        }


        if (StringUtils.isNotEmpty(professionalTitleJsonArray)) {
            JSONArray jsonArray = JacksonUtils.parseToJSONArray(professionalTitleJsonArray);
            if (CollectionUtils.isNotEmpty(jsonArray)) {
                fullCount++;
            }
        }

        if (StringUtils.isNotEmpty(summary)) {
            fullCount++;
        }

        if (StringUtils.isNotEmpty(skillsJsonArray)) {
            JSONArray jsonArray = JacksonUtils.parseToJSONArray(skillsJsonArray);
            if (CollectionUtils.isNotEmpty(jsonArray)) {
                fullCount++;
            }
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
