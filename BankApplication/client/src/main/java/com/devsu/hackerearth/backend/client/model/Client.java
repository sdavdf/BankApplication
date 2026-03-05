package com.devsu.hackerearth.backend.client.model;

import javax.persistence.Entity;
import javax.persistence.Table;
import lombok.*;

@Getter
@Setter
@Entity
@Table(name = "clients")
public class Client extends Person {

	private String password;
	private boolean isActive;

}
