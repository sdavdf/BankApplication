package com.devsu.hackerearth.backend.account.model;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "accounts")
public class Account extends Base {

    @Column(nullable = false)
    private String number;

    @Column(nullable = false)
	private String type;

    @Column(nullable = false)
	private double initialAmount;

    @Column(nullable = false)
	private boolean isActive;

    @Column(name = "account_id", nullable = false)
    private Long clientId;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private List<Transaction> transactions;

}
