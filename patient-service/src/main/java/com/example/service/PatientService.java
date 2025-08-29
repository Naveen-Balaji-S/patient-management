package com.example.service;

import com.example.Mapper.PatientMapper;
import com.example.dto.PatientRequestDTO;
import com.example.exception.EmailAlreadyExistsException;
import com.example.exception.PatientNotFoundException;
import com.example.model.Patient;
import com.example.repository.PatientRepository;
import com.example.dto.PatientResponseDTO;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service 
public class PatientService {

    @Autowired
    PatientRepository patientRepository;

    public List<PatientResponseDTO> getPatients(){

        List<Patient> patients = patientRepository.findAll();

        List<PatientResponseDTO> patientResponseDTOS =patients.stream().map(patient-> PatientMapper.toDTO(patient)).toList();
        //Same as List<PatientResponseDTO> patientResponseDTOS =patients.stream().map(PatientMapper::toDTO).toList();

        return patientResponseDTOS;
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO){
        if(patientRepository.existsByEmail(patientRequestDTO.getEmail())){
            throw new EmailAlreadyExistsException("A patient with this email"+patientRequestDTO.getEmail()+"already exists");
        }   

        else{
            Patient newpatient = patientRepository.save(PatientMapper.toModel(patientRequestDTO));
            return PatientMapper.toDTO(newpatient);
        }
    }

    public PatientResponseDTO updatePatient( PatientRequestDTO patientRequestDTO, UUID id){
        Patient patient = patientRepository.findById(id).orElseThrow(
                ()->new PatientNotFoundException("Patient not found with id:"+id) );

        /*Before this we only checked whether the email are same or not. Clash happens when 2 users have same e-mail id even if
            both have different id's.
          Now we throw only if both email and id are there present already.
         */
        if(patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(),id)){
            throw new EmailAlreadyExistsException("A patient with this email"+patientRequestDTO.getEmail()+"already exists");
        }

        else{
            patient.setName(patientRequestDTO.getName());
            patient.setAddress(patientRequestDTO.getAddress());
            patient.setEmail(patientRequestDTO.getEmail());
            patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));

            Patient newpatient = patientRepository.save(patient);
            return PatientMapper.toDTO(newpatient);
        }
    }

    public void deletePatient(UUID id){
        patientRepository. deleteById(id);
    }
}
