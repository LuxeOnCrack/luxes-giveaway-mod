package com.luxe.giveaway;

import java.util.*;

public final class GiveawayManager {
    public enum Game { CLASSIC_DRAW("Classic draw"), LAST_ENTRY("Last entrant"), LUCKY_PICK("Lucky pick"); public final String label; Game(String s){label=s;} }
    private final LinkedHashMap<String,String> entrants = new LinkedHashMap<>();
    private final Random random = new Random();
    private boolean active;
    private long endAt;
    private String prize = "$1,000,000";
    private String game = "Classic draw";
    public synchronized void start(int seconds, String prize, boolean classic, boolean last, boolean lucky) {
        entrants.clear(); this.prize=prize; List<Game> enabled=new ArrayList<>();
        if(classic)enabled.add(Game.CLASSIC_DRAW); if(last)enabled.add(Game.LAST_ENTRY); if(lucky)enabled.add(Game.LUCKY_PICK);
        if(enabled.isEmpty()) enabled.add(Game.CLASSIC_DRAW);
        game=enabled.get(random.nextInt(enabled.size())).label;
        endAt=System.currentTimeMillis()+Math.max(10,seconds)*1000L; active=true;
    }
    public synchronized boolean enter(String username) { if(!active||username==null||username.isBlank())return false; return entrants.putIfAbsent(username.toLowerCase(Locale.ROOT),username)==null; }
    public synchronized String finish() {
        if(!active)return null; active=false; if(entrants.isEmpty())return null;
        List<String> names=new ArrayList<>(entrants.values());
        String winner=switch(game){case "Last entrant" -> names.get(names.size()-1); case "Lucky pick" -> names.get(random.nextInt(names.size())); default -> names.get(random.nextInt(names.size()));};
        return winner;
    }
    public synchronized boolean isActive(){return active;}
    public synchronized long secondsLeft(){return active?Math.max(0,(endAt-System.currentTimeMillis())/1000):0;}
    public synchronized int entrantCount(){return entrants.size();}
    public synchronized String prize(){return prize;}
    public synchronized String game(){return game;}
    public synchronized boolean expired(){return active&&System.currentTimeMillis()>=endAt;}
}
