package com.cgzd.common.account.vo.kts.userdata;

import lombok.Data;

import java.util.List;

/**
 * 教育心理云后台管理 数据导入返回结果实体
 * @author wangnan
 * @create 2022/2/12
 */
@Data
public class ImportResultData {
    private String downloadErrorInfoKey;
    private List<String> errorRecordList;
    private boolean complete;
}
