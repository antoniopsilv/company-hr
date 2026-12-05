package com.company.hr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;




@SpringBootApplication
public class CompanyHrApplication {

	public static void main(String[] args) {
		SpringApplication.run(CompanyHrApplication.class, args);
		System.out.println("teste subiu");
	}

}
