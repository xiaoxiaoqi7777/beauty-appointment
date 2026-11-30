package com.lsy.beautyappointment.vo;

import com.lsy.beautyappointment.entity.Doctor;
import lombok.Data;

import java.io.Serializable;

/**
 * 医生展示对象，附带门店名称。
 */
@Data
public class DoctorVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long storeId;
    private String storeName;
    private String doctorName;
    private String avatar;
    private String title;
    private String introduction;
    private String phone;
    private Integer status;

    public static DoctorVO of(Doctor doctor, String storeName) {
        DoctorVO vo = new DoctorVO();
        vo.setId(doctor.getId());
        vo.setStoreId(doctor.getStoreId());
        vo.setStoreName(storeName);
        vo.setDoctorName(doctor.getDoctorName());
        vo.setAvatar(doctor.getAvatar());
        vo.setTitle(doctor.getTitle());
        vo.setIntroduction(doctor.getIntroduction());
        vo.setPhone(doctor.getPhone());
        vo.setStatus(doctor.getStatus());
        return vo;
    }
}
