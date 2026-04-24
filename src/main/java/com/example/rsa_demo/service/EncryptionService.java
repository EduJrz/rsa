package com.example.rsa_demo.service;

import com.example.rsa_demo.dto.DecryptResponse;
import com.example.rsa_demo.dto.EncryptResponse;
import com.example.rsa_demo.entity.MessageEntity;

import java.util.List;

public interface EncryptionService {

    EncryptResponse encryptAndSave(String plainText, String xSource);

    DecryptResponse decryptById(Long id);

    DecryptResponse decryptRaw(String jweToken);

    List<MessageEntity> listAll();
}
