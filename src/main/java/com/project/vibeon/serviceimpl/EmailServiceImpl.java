package com.project.vibeon.serviceimpl;

import com.project.vibeon.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;



@Service
public class EmailServiceImpl implements EmailService {
    private static final Logger logger=(Logger) LoggerFactory.getLogger(EmailServiceImpl.class);
    @Autowired
    private JavaMailSender javaMailSender;
    @Value("${app.frontend.url:http://localhost:4200}")
    private String frontEndUrl;
    @Value("${spring.mail.username}")
    private String fromEmail;
    public void sendCredentialEmail(String toEmail, String userName, String password){
      try{
          SimpleMailMessage message=new SimpleMailMessage();
          message.setFrom(fromEmail);
          message.setTo(toEmail);
          message.setSubject("Musify - Your Temporary Password");
          String emailBody="Hi"+userName+ ",\n\n"+"We received a request to reset your password.Here is your temporary password:\n\n"
                  +"Temporary Password: "+password+"\n\n"
                  +"Please use this temporary password to log in to your account.\n\n"
                  +"IMPORTANT: for security reason,please change your password immediately after logging in.\n\n"
                  +"You can log in at: "+frontEndUrl+ "/login\n\n"
                  +"If you didn't request a password reset,please contact our support team immediately.\n\n"
                  +"Best regards,\n"
                  +"Musify team";
          message.setText(emailBody);
          javaMailSender.send(message);
          logger.info("Temporary password email sned to {}",toEmail);
      }catch (Exception ex){
         logger.error("Failed to send temporary password email to {}: {}",toEmail,ex.getMessage());
         throw new RuntimeException("Failed to send temporary password");
      }
    }

    @Override
    public void sendWelcomeEmail(String toEmail, String userName, String password) {
         try{
           SimpleMailMessage simpleMailMessage=new SimpleMailMessage();
           simpleMailMessage.setFrom(fromEmail);
           simpleMailMessage.setTo(toEmail);
           simpleMailMessage.setSubject("Welcome to Musify -Your Account is Ready");

             String emailBody = "Hello " + userName + ",\n\n"
                     +"Temporary Password: "+password+"\n\n"
                     + "Welcome to Musify! Your account is now active.\n"
                     + "You can log in at: " + frontEndUrl + "\n\n"
                     + "Enjoy your music journey!\n"
                     + "The Musify Team";
            simpleMailMessage.setText(emailBody);
            javaMailSender.send(simpleMailMessage);
         }catch (Exception ex){
             logger.error("Failed to send welcome email to to {}:{}",toEmail,ex.getMessage());
         }
    }
}
