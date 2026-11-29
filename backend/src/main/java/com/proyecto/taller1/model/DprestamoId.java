package com.proyecto.taller1.model;
import java.io.Serializable;
import java.util.Objects;
public class DprestamoId implements Serializable {
 public Integer codp;
 public Integer codinv;
 public DprestamoId() {}
 public DprestamoId(Integer codp,Integer codinv){this.codp=codp;this.codinv=codinv;}
 @Override public boolean equals(Object o){if(this==o)return true;if(!(o instanceof DprestamoId d))return false;return Objects.equals(codp,d.codp)&&Objects.equals(codinv,d.codinv);}
 @Override public int hashCode(){return Objects.hash(codp,codinv);}
}
