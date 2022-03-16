
import java.util.Collection;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantSearchParam;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantTrainingBackgroundDto;
import com.cgzd.domain.account.util.kts.BCryptUtils;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;

import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantAddParam;
import org.junit.Test;

import static java.lang.System.out;

/**
 * @author wangnan
 * @create 2022/3/14
 */
public class TestConsultant {

    @Test
    public void testCreateAddParam(){
        List<ConsultantTrainingBackgroundDto> trainingBackgrounds = new ArrayList<>();
        ConsultantTrainingBackgroundDto trainingBackgroundDto = new ConsultantTrainingBackgroundDto();
        trainingBackgroundDto.setStartDate(new Date());
        trainingBackgroundDto.setEndDate(new Date());
        trainingBackgroundDto.setOrgName("orgName-11");
        trainingBackgroundDto.setTitleName("titleName-11");

        trainingBackgrounds.add(trainingBackgroundDto);

        LinkedHashSet<String> naturals = new LinkedHashSet();
        naturals.add("natural/2022/03/12/RqUnCE92gOHeVskwz6c9EPESdEfdsc7I6K1Uq509.jpeg");
        naturals.add("natural/2022/03/13/nNYhy0a5Gqd0djNNQK5ji0TN7kUJOz26ZOzkMBiH.jpeg");
        LinkedHashSet<String> skills = new LinkedHashSet<>();
        skills.add("workplace");
        skills.add("family");
        LinkedHashSet<String> professionalTitles = new LinkedHashSet<>();
        professionalTitles.add("自定义技能2");
        professionalTitles.add("自定义技能2");
        ConsultantAddParam consultantAddParam = new ConsultantAddParam();
        consultantAddParam.setLoginName("login-test-1");
        consultantAddParam.setPassword("ad");
        consultantAddParam.setOrgId(0);
        consultantAddParam.setProfessionalTitles(professionalTitles);
        consultantAddParam.setSkills(skills);
        consultantAddParam.setMessage("message");
        consultantAddParam.setSummary("summary");
        consultantAddParam.setNaturals(naturals);
        consultantAddParam.setEducation("education");
        consultantAddParam.setTrainingBackgrounds(trainingBackgrounds);
        consultantAddParam.setRealName("001");
        consultantAddParam.setGender(1);
        consultantAddParam.setPhone("123121");
        consultantAddParam.setIdCard("1789765");
        consultantAddParam.setBirthday(new Date());
        consultantAddParam.setRegionCodes(Lists.newArrayList(110000,110100,110105));
        consultantAddParam.setAvatar("");


         out.println(JSONUtil.toJsonStr(consultantAddParam));
    }
    @Test
    public void testSearchParam(){
        ConsultantSearchParam param = new ConsultantSearchParam();
        param.setStatus(0);
        param.setRealName("");
        param.setPhone("");
        param.setOrgId(0);
        param.setSource("");
        param.setRegionList(Lists.newArrayList());
        param.setKeyword("");
        param.setSchools(0);
        param.setGrades(0);
        param.setClasses(0);
        param.setPageNum(0);
        param.setPageSize(0);


    }
    @Test
    public void test(){
        boolean admin = BCryptUtils.checkpw("admin", "$2y$10$6KdBNAwIKax52mRE4ThTyOxCDA.QKcbrjO/p.dtfNMuKaBsiSOcaS");
        //$2y$10$6KdBNAwIKax52mRE4ThTyOxCDA.QKcbrjO/p.dtfNMuKaBsiSOcaS

        System.out.println(admin);
    }
}
