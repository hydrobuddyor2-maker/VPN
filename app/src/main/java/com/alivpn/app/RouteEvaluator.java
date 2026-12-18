package com.alivpn.app;
import java.util.*;
public final class RouteEvaluator {
 public enum Transport { LOCAL_ANTIDPI, WIREGUARD, VLESS_REALITY, HYSTERIA2, IKEV2 }
 public static final class Sample {
 public final Transport transport; public final String id; public final int attempts, successes; public final long medianMillis; public final boolean verified, authorized;
 public Sample(Transport t,String id,int attempts,int successes,long medianMillis,boolean verified,boolean authorized){
 if(t==null||id==null||id.isEmpty()||attempts<1||successes<0||successes>attempts||medianMillis<0)throw new IllegalArgumentException("Invalid measurement");
 this.transport=t;this.id=id;this.attempts=attempts;this.successes=successes;this.medianMillis=medianMillis;this.verified=verified;this.authorized=authorized;}
 public double score(){return 100.0*successes/attempts-Math.min(30,medianMillis/100.0);}
 public boolean eligible(){return authorized&&verified&&attempts>=3&&successes>=3&&successes/(double)attempts>=0.8;}
 }
 public static Optional<Sample> choose(Collection<Sample> samples,String current){
 Sample best=null,active=null;
 for(Sample s:samples){if(!s.eligible())continue;if(s.id.equals(current))active=s;if(best==null||s.score()>best.score())best=s;}
 if(active!=null&&best!=null&&best.score()-active.score()<8)return Optional.of(active);
 return Optional.ofNullable(best);
 }
}
