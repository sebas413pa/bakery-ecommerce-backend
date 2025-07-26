package org.wms.dto;
import org.wms.model.Provider;

public class ProviderDto {
    private String name;
    private String email;
    private String phone;
    private String address;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public ProviderDto(Provider provider) {
        this.name = provider.getName();
        this.email = provider.getEmail();
        this.phone = provider.getPhone();
        this.address = provider.getAddress();
    }

}
