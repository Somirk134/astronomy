package com.tianwen.astronomy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tianwen.astronomy.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("tw_team_member")
@EqualsAndHashCode(callSuper = true)
public class TeamMember extends BaseEntity {

    private String name;
    private String photoUrl;
    private String positionTitle;
    private String departmentName;
    private String grade;
    private String responsibility;
    private String contact;
    private String profile;
    private Integer sortOrder;
    private String status;
}
