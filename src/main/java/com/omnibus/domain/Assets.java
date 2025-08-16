package com.omnibus.domain;

import java.util.UUID;

import com.omnibus.domain.timelines.TimeLine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "asset", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@Builder
public class Assets {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    private String contentType;
    
    @Column(unique = true, name = "file_name")
    private String fileName;

    @Column(unique = true, name = "encrypt_file_name")
    private String encryptFileName;

    @Column(unique = true, name = "full_url")
    private String fullUrl;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "timeline_pk", referencedColumnName = "timeline_id", nullable = true)
    private TimeLine timeLine;

    public void setRelationShip(final TimeLine timeLine){
        this.timeLine = timeLine;
        timeLine.getAssets().add(this);
    }
}
