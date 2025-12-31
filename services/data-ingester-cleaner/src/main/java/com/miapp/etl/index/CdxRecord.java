package com.miapp.etl.index;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CdxRecord {
    public String url;

    @JsonProperty("mime")
    public String mimeType;

    @JsonProperty("status")
    public String httpStatus;

    public String digest;
    public String length;
    public String offset;
    public String filename;

    // Campo auxiliar para saber de qué medio vino (se llena post-fetch)
    public String sourceTag;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(String httpStatus) {
        this.httpStatus = httpStatus;
    }

    public String getDigest() {
        return digest;
    }

    public void setDigest(String digest) {
        this.digest = digest;
    }

    public String getLength() {
        return length;
    }

    public void setLength(String length) {
        this.length = length;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getSourceTag() {
        return sourceTag;
    }

    public void setSourceTag(String sourceTag) {
        this.sourceTag = sourceTag;
    }

    @Override
    public String toString() {
        return "CdxRecord{" +
                "url='" + url + '\'' +
                ", mimeType='" + mimeType + '\'' +
                ", httpStatus='" + httpStatus + '\'' +
                ", digest='" + digest + '\'' +
                ", length='" + length + '\'' +
                ", offset='" + offset + '\'' +
                ", filename='" + filename + '\'' +
                ", sourceTag='" + sourceTag + '\'' +
                '}';
    }
}