package org.lyxtest.langchainforjava.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.lyxtest.langchainforjava.Entity.Appointment;
import org.springframework.stereotype.Service;

public interface AppointmentService extends IService<Appointment> {
    Appointment getOne(Appointment appointment);
}
