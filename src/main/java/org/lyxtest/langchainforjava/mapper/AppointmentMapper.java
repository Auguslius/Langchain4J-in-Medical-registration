package org.lyxtest.langchainforjava.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.lyxtest.langchainforjava.Entity.Appointment;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

}
