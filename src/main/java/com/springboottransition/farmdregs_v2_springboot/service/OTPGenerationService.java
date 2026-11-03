package com.springboottransition.farmdregs_v2_springboot.service;

import org.springframework.stereotype.Service;

@Service
public class OTPGenerationService {

    public String getOtp(String regToken){//only accessible to an initialized variable or object
        if(regToken != null)
            return generateOtp();
        else{
            return "OTP generation failed - regToken = null";
        }
    }

    private String generateOtp() {

        java.security.SecureRandom secureRandom = new java.security.SecureRandom();
        // Generates a cryptographically strong random integer from 0 to 999999
        int number = secureRandom.nextInt(1000000);
        // Securely handles leading zeros and guarantees exactly 6 digits as a String
        return String.format("%06d", number);

//        try {
//            MessageDigest digest = MessageDigest.getInstance("SHA-256");
//            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
//            StringBuilder numeric = new StringBuilder();
//            for (byte b : hash) {
//                int val = Math.abs((int) b);
//                numeric.append(val % 10);
//                if (numeric.length() == 6) break;
//            }
//            while (numeric.length() < 6) {
//                numeric.append("0");
//            }
//
//            return numeric.toString();
//        } catch (NoSuchAlgorithmException e) {
//             throw new RuntimeException("SHA-256 algorithm unavailable", e);
//        }
    }

}
