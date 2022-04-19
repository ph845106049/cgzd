
import java.util.Collection;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherAddParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherTrainingBackgroundDto;
import com.google.common.collect.Lists;
import java.util.Date;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import java.util.LinkedHashSet;import com.cgzd.common.account.dto.kts.backend.user.psyteacher.PsyteacherInfoParam;
import org.junit.Test;

import static java.lang.System.out;

/**
 * @author wangnan
 * @create 2022/3/16
 */
public class PsyteacherTest {

    @Test
    public void testPsyteacherSearchParam(){
        PsyteacherInfoParam param = new PsyteacherInfoParam();
        PsyteacherTrainingBackgroundDto trainingBackgroundDto = new PsyteacherTrainingBackgroundDto();
        trainingBackgroundDto.setStartDate(new Date());
        trainingBackgroundDto.setEndDate(new Date());
        trainingBackgroundDto.setOrgName("");
        trainingBackgroundDto.setTitleName("");

        param.setLoginName("");
        param.setRegionList(Lists.newArrayList());
        param.setOfficeGradeClass(new SchoolDto());
        param.setProfessionalTitles(new LinkedHashSet<String>());
        param.setSkills(new LinkedHashSet<String>());
        param.setMessage("");
        param.setSummary("");
        param.setNaturals(new LinkedHashSet<String>());
        param.setEducation("");
        param.setTrainingBackgrounds(Lists.newArrayList(trainingBackgroundDto));
        param.setRealName("");
        param.setGender(0);
        param.setPhone("");
        param.setIdCard("");
        param.setBirthday(new Date());
        param.setRegionCodes(Lists.newArrayList());
        param.setAvatar("");
         out.println(JSONUtil.toJsonStr(param));
    }

    @Test
    public  void testSearchParam(){
        PsyteacherSearchParam psyteacherSearchParam = new PsyteacherSearchParam();
        psyteacherSearchParam.setRegionList(Lists.newArrayList());
        psyteacherSearchParam.setSchools(0);
        psyteacherSearchParam.setGrades(0);
        psyteacherSearchParam.setClasses(0);
        psyteacherSearchParam.setRealName("");
        psyteacherSearchParam.setRegionList(Lists.newArrayList());
        psyteacherSearchParam.setKeyword("");
        psyteacherSearchParam.setSchools(0);
        psyteacherSearchParam.setGrades(0);
        psyteacherSearchParam.setClasses(0);
        psyteacherSearchParam.setPageNum(0);
        psyteacherSearchParam.setPageSize(0);
        out.println(JSONUtil.toJsonStr(psyteacherSearchParam));

    }
}
