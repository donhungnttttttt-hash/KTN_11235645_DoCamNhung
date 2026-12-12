package vn.syp.tms.reporting;

import java.util.*;

/** Count each case once; Fixed is tested, but only OK counts as passed. */
public final class ReportMetrics {
    private ReportMetrics() {}
    public static boolean excluded(Object value) { return Boolean.TRUE.equals(value) || value instanceof Number n && n.intValue()!=0; }
    public static Map<String,Object> calculate(List<Map<String,Object>> rows) {
        long na=0,ok=0,ng=0,pending=0,fixed=0;
        for(var row:rows) {
            if(excluded(row.get("excluded"))) { na++;continue; }
            switch(String.valueOf(row.get("resultCode"))) { case "OK"->ok++;case "NG"->ng++;case "P"->pending++;case "FIXED"->fixed++;default->{} }
        }
        return counts(rows.size(),na,ok,ng,pending,fixed);
    }
    public static Map<String,Object> counts(long total,long na,long ok,long ng,long pending) {
        return counts(total,na,ok,ng,pending,0);
    }
    public static Map<String,Object> counts(long total,long na,long ok,long ng,long pending,long fixed) {
        long applicable=total;
        var result=new LinkedHashMap<String,Object>();
        result.put("total",total);result.put("na",na);result.put("applicable",applicable);
        result.put("ok",ok);result.put("ng",ng);result.put("pending",pending);result.put("fixed",fixed);result.put("notRun",total-na-ok-ng-pending-fixed);
        result.put("tested",ok+ng+pending+fixed+na);
        result.put("executionPercent",percent(ok+ng+pending+fixed+na,total));result.put("passPercent",percent(ok,total));return result;
    }
    private static Double percent(long value,long denominator) { return denominator==0?0d:Math.round(value*10000.0/denominator)/100.0; }
    public static List<Map<String,Object>> group(List<Map<String,Object>> rows,String key,String name) {
        var groups=new LinkedHashMap<Object,List<Map<String,Object>>>();
        rows.forEach(row->groups.computeIfAbsent(row.get(key),ignored->new ArrayList<>()).add(row));
        return groups.entrySet().stream().map(entry->{var metrics=calculate(entry.getValue());metrics.put("id",entry.getKey());metrics.put("name",entry.getValue().getFirst().get(name));return metrics;}).toList();
    }
    public static Map<String,Object> aggregate(List<Map<String,Object>> groups) {
        long total=0,na=0,ok=0,ng=0,pending=0,fixed=0;
        for(var row:groups) {total+=number(row,"total");na+=number(row,"na");ok+=number(row,"ok");ng+=number(row,"ng");pending+=number(row,"pending");fixed+=((Number)row.getOrDefault("fixed",0L)).longValue();}
        return counts(total,na,ok,ng,pending,fixed);
    }
    public static List<Map<String,Object>> groupedAggregates(List<Map<String,Object>> rows,String key,String name) {
        var groups=new LinkedHashMap<Object,List<Map<String,Object>>>();
        rows.forEach(row->groups.computeIfAbsent(row.get(key),ignored->new ArrayList<>()).add(row));
        return groups.entrySet().stream().map(entry->{var result=aggregate(entry.getValue());result.put("id",entry.getKey());result.put("name",entry.getValue().getFirst().get(name));return result;}).toList();
    }
    private static long number(Map<String,Object> row,String key) {return ((Number)row.get(key)).longValue();}
}
