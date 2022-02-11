package com.cgzd.domain.account.component.kts;

import cn.hutool.core.collection.CollectionUtil;
import com.cgzd.common.account.dto.kts.backend.dept.DeptInfoDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangnan
 * @create 2022/2/11
 */
@Slf4j
@Component
public class KtsDeptComponent {
    public static final String TYPE_CLASS="class";
    public static final String TYPE_GRADE="grade";

    public List<DeptInfoDto> getDeptInfoByIds(Collection<Integer> deptIds) {
        if (CollectionUtil.isEmpty(deptIds)) {
            return new ArrayList<>();
        }
        List<Integer> ids = deptIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        //todo: 模拟数据
        List<DeptInfoDto> infoDtos = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            int id = ids.get(i);
            DeptInfoDto deptInfoDto = new DeptInfoDto();
            deptInfoDto.setId(id);
            deptInfoDto.setName(String.format("dept-name-mock-%s",id));
            deptInfoDto.setNameAlias(String.format("dept-nameAlias-mock-%s",id));
            deptInfoDto.setType(TYPE_CLASS);
            if (i % 2 == 0) {
                deptInfoDto.setType(TYPE_GRADE);
            }
            infoDtos.add(deptInfoDto);
        }

        return infoDtos;
    }

    public  Map<Integer, DeptInfoDto>getDeptInfoMapByIds(Collection<Integer> deptIds) {
        List<DeptInfoDto> officeInfoByIds = getDeptInfoByIds(deptIds);
        Map<Integer, DeptInfoDto> map = officeInfoByIds.stream().collect(Collectors.toMap(DeptInfoDto::getId, Function.identity(), (o, n) -> o));
        return map;
    }
}
