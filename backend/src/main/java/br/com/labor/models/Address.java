package br.com.labor.models;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import br.com.labor.models.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "addresses")
public class Address extends AuditableEntity {

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "zip_code", length = 8, nullable = false, columnDefinition = "char(8)")
    private String zipCode;

    @Column(name = "street", length = 100, nullable = false)
    private String street;

    @Column(name = "number", length = 10, nullable = false)
    private String number;

    @Column(name = "district", length = 50, nullable = false)
    private String district;

    @Column(name = "city", length = 50, nullable = false)
    private String city;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "state", length = 2, nullable = false, columnDefinition = "char(2)")
    private String state;

    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

    protected Address() {
    }

    public Address(AddressData data) {
        apply(data);
    }

    /**
     * Updates the address and tells whether the location changed, which invalidates the coordinates
     * (same fields the legacy {@code End::saving} hook watched).
     */
    public boolean update(AddressData data) {
        boolean locationChanged = !Objects.equals(zipCode, data.zipCode()) || !Objects.equals(street, data.street())
                || !Objects.equals(number, data.number()) || !Objects.equals(city, data.city())
                || !Objects.equals(state, data.state());
        apply(data);
        if (locationChanged) {
            latitude = null;
            longitude = null;
        }
        return locationChanged;
    }

    public void setCoordinates(BigDecimal latitude, BigDecimal longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    /** Free-text query sent to the geocoder. */
    public String geocodingQuery() {
        return street + ", " + number + ", " + district + ", " + city + " - " + state + ", Brazil";
    }

    private void apply(AddressData data) {
        this.zipCode = data.zipCode();
        this.street = data.street();
        this.number = data.number();
        this.district = data.district();
        this.city = data.city();
        this.state = data.state();
    }

    public String getZipCode() {
        return zipCode;
    }

    public String getStreet() {
        return street;
    }

    public String getNumber() {
        return number;
    }

    public String getDistrict() {
        return district;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    /** Normalized address values (zip code with digits only, state in upper case). */
    public record AddressData(String zipCode, String street, String number, String district, String city, String state) {
    }
}
