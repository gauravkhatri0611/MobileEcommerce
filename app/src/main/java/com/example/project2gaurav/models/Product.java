package com.example.project2gaurav.models;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

public class Product implements Parcelable {

    private String id;
    private String name;
    private String shortDescription;
    private String description;
    private String imageUrl;
    private double price;
    private List<String> imageUrls;

    private String extraDetails;

    public Product() {
        // Firebase needs a no-arg constructor to deserialize
    }

    public Product(String id,
                   String name,
                   String shortDescription,
                   String description,
                   String imageUrl,
                   double price,
                   List<String> imageUrls) {
        this.id = id;
        this.name = name;
        this.shortDescription = shortDescription;
        this.description = description;
        this.imageUrl = imageUrl;
        this.price = price;
        this.imageUrls = imageUrls;
        this.extraDetails = null;
    }

    public Product(String id,
                   String name,
                   String shortDescription,
                   String description,
                   String imageUrl,
                   double price,
                   List<String> imageUrls,
                   String extraDetails) {
        this.id = id;
        this.name = name;
        this.shortDescription = shortDescription;
        this.description = description;
        this.imageUrl = imageUrl;
        this.price = price;
        this.imageUrls = imageUrls;
        this.extraDetails = extraDetails;
    }

    protected Product(Parcel in) {
        id = in.readString();
        name = in.readString();
        shortDescription = in.readString();
        description = in.readString();
        imageUrl = in.readString();
        price = in.readDouble();
        imageUrls = new ArrayList<>();
        in.readStringList(imageUrls);
        extraDetails = in.readString();
    }

    public static final Creator<Product> CREATOR = new Creator<Product>() {
        @Override
        public Product createFromParcel(Parcel in) {
            return new Product(in);
        }

        @Override
        public Product[] newArray(int size) {
            return new Product[size];
        }
    };

    public String getId() { return id; }
    public String getName() { return name; }
    public String getShortDescription() { return shortDescription; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public double getPrice() { return price; }
    public List<String> getImageUrls() { return imageUrls; }

    public String getExtraDetails() { return extraDetails; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setPrice(double price) { this.price = price; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }

    public void setExtraDetails(String extraDetails) { this.extraDetails = extraDetails; }

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeString(shortDescription);
        dest.writeString(description);
        dest.writeString(imageUrl);
        dest.writeDouble(price);
        dest.writeStringList(imageUrls != null ? imageUrls : new ArrayList<>());
        dest.writeString(extraDetails);
    }
}
