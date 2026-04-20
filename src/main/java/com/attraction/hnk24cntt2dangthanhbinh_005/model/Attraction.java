package com.attraction.hnk24cntt2dangthanhbinh_005.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class Attraction {
    private Long id;
    @NotBlank(message = "tên địa danh không được để trống")
    @Size(min = 10, max = 200, message = "Tên thiết bị phải từ 10 đến 200 ký tự")
    private String name;
    @NotBlank(message = "Tên thành phố không được để trống")
    private String location;

    private String description;

    private double rating;

    private String coverImage;



    public Attraction(){

    }
    public Attraction(Long id,String name,String location,String description,double rating,String coverImage){
        this.id = id;
        this.name =name;
        this.location = location;
        this.description =description;
        this.rating =rating;
        this.coverImage = coverImage;

    }
    // phương thức getter setter
    public Long getId(){
        return id;
    }
    public String getName(){
        return name;

    }
    public String getLocation(){
        return location;
    }
    public String getDescription(){
        return description;
    }
    public double getRating(){
        return rating;
    }
    public String getCoverImage(){
        return coverImage;
    }
    public void setId(Long id){
        this.id =id;
    }
    public void setName(String name){
        this.name= name;

    }
    public void setLocation(String location){
        this.location = location;
    }
    public void setDescription(String description){
        this.description = description;
    }
    public void setRating(double rating){
        this.rating =rating;
    }
    public void setCoverImage(String coverImage){
        this.coverImage = coverImage;
    }





}
