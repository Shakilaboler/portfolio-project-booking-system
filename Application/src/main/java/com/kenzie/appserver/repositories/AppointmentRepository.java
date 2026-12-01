package com.kenzie.appserver.repositories;

import com.kenzie.appserver.repositories.model.AppointmentRecord;
import org.socialsignin.spring.data.dynamodb.repository.EnableScan;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

@EnableScan
public interface AppointmentRepository extends CrudRepository<AppointmentRecord, String> {

    /** doctorId is not a key, so this is a filtered scan. Fine for a small clinic. */
    List<AppointmentRecord> findByDoctorId(String doctorId);
}
