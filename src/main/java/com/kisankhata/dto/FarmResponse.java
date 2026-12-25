package com.kisankhata.dto;
import com.kisankhata.entity.Farm;


public record FarmResponse(Long id, String name, String location) {

	public static FarmResponse from(Farm farm) {
		return new FarmResponse(farm.getId(), farm.getName(), farm.getLocation());
	}
}
