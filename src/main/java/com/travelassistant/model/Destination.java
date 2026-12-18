package com.travelassistant.model;

import java.math.BigDecimal;

public class Destination {
	private Long destinationId;
	private String name;
	private String state;
	private String country;
	private String region;
	private String description;
	private BigDecimal averageBudget;
	private String bestSeason;
	private Boolean hasBeaches;

	public Destination() {
	}

	public Long getDestinationId() {
		return destinationId;
	}

	public void setDestinationId(Long destinationId) {
		this.destinationId = destinationId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public BigDecimal getAverageBudget() {
		return averageBudget;
	}

	public void setAverageBudget(BigDecimal averageBudget) {
		this.averageBudget = averageBudget;
	}

	public String getBestSeason() {
		return bestSeason;
	}

	public void setBestSeason(String bestSeason) {
		this.bestSeason = bestSeason;
	}

	public Boolean getHasBeaches() {
		return hasBeaches;
	}

	public void setHasBeaches(Boolean hasBeaches) {
		this.hasBeaches = hasBeaches;
	}
}
