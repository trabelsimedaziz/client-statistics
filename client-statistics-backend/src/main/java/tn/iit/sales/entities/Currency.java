package tn.iit.sales.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A currency used by invoices and products. */
@Entity
@Table(name = "currency")
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Code such as TND or EUR. */
    @Column(nullable = false, unique = true, length = 3)
    private String code;

    /** Number of decimals: 3 for TND, 2 for EUR. */
    @Column(name = "minor_units", nullable = false)
    private int minorUnits;

    /** Empty constructor, required by JPA. */
    public Currency() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long value) {
        this.id = value;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String value) {
        this.code = value;
    }

    public int getMinorUnits() {
        return minorUnits;
    }

    public void setMinorUnits(int value) {
        this.minorUnits = value;
    }
}
