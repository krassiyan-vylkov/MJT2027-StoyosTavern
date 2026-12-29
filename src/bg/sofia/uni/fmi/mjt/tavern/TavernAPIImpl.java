package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.event.Cheat;
import bg.sofia.uni.fmi.mjt.tavern.event.Drink;
import bg.sofia.uni.fmi.mjt.tavern.event.Event;
import bg.sofia.uni.fmi.mjt.tavern.event.Insult;
import bg.sofia.uni.fmi.mjt.tavern.event.Leave;
import bg.sofia.uni.fmi.mjt.tavern.event.Pay;
import bg.sofia.uni.fmi.mjt.tavern.exception.BannedGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.exception.CheatingException;
import bg.sofia.uni.fmi.mjt.tavern.exception.GuestAlreadyInsideException;
import bg.sofia.uni.fmi.mjt.tavern.exception.InsultException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.guest.Mood;

public class TavernAPIImpl implements TavernAPI {

    private Guest[] guestsInside = new Guest[INITIAL_TAVERN_SIZE];
    private Guest[] bannedGuests = new Guest[INITIAL_TAVERN_SIZE];
    private int guestCount = 0;
    private int bannedCount = 0;
    private final int rakiaPrice;
    private static final int INITIAL_TAVERN_SIZE = 100;
    private static final int NOT_IN_TAVERN = -1;

    public TavernAPIImpl(int rakiaPrice) {
        if (rakiaPrice <= 0) {
            throw new IllegalArgumentException("Price of rakia must be a positive number");
        }
        this.rakiaPrice = rakiaPrice;
    }

    @Override
    public void admit(Guest guest) {
        if (guest == null) {
            throw new IllegalArgumentException("Guest must not be null");
        }
        if (isBanned(guest.getName())) {
            throw new BannedGuestException("Guest has been banned from the tavern");
        }
        if (indexInTavernOf(guest.getName()) != NOT_IN_TAVERN) {
            throw new GuestAlreadyInsideException("Guest is already inside the tavern");
        }
        if (guestCount == guestsInside.length) {
            Guest[] temp = new Guest[2 * guestsInside.length];
            System.arraycopy(guestsInside, 0, temp, 0, guestsInside.length);
            guestsInside = temp;
        }
        guest.reset();
        guestsInside[guestCount] = guest;
        guestCount++;
    }

    @Override
    public void handle(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event must not be null");
        }
        switch (event) {
            case Cheat cheatEvent -> {
                int indexInTavernOfCheater = indexInTavernOf(cheatEvent.cheater());
                int indexInTavernOfVictim = indexInTavernOf(cheatEvent.victim());
                if (indexInTavernOfCheater == NOT_IN_TAVERN || indexInTavernOfVictim == NOT_IN_TAVERN) {
                    throw new NoSuchGuestException("There is no such guest in the tavern right now");
                }
                Guest cheater = guestsInside[indexInTavernOfCheater];
                Guest victim = guestsInside[indexInTavernOfVictim];
                victim.reactOnCheating();
                for (int i = 0; i < guestCount; i++) {
                    if (i == indexInTavernOfCheater || i == indexInTavernOfVictim) {
                        continue;
                    }
                    guestsInside[i].influenceMood(victim);
                }
                if (victim.getMood() == Mood.BRAWLING) {
                    removeGuestAt(indexInTavernOfCheater);
                    if (indexInTavernOfCheater < indexInTavernOfVictim) {
                        indexInTavernOfVictim--;
                    }
                    removeGuestAt(indexInTavernOfVictim);
                    banGuest(cheater);
                    banGuest(victim);
                    throw new BrawlException("A brawl occurred", new CheatingException("Brawl occurred because of cheating"));
                }

            }
            case Drink drinkEvent -> {
                Guest drinkingGuest = getTavernGuestByName(drinkEvent.guest());
                drinkingGuest.order(drinkEvent.rakias(), rakiaPrice);
            }
            case Insult insultEvent -> {
                int indexInTavernOfBully = indexInTavernOf(insultEvent.from());
                int indexInTavernOfInsulted = indexInTavernOf(insultEvent.to());
                if (indexInTavernOfBully == NOT_IN_TAVERN || indexInTavernOfInsulted == NOT_IN_TAVERN) {
                    throw new NoSuchGuestException("There is no such guest in the tavern right now");
                }
                Guest bully = guestsInside[indexInTavernOfBully];
                Guest insulted = guestsInside[indexInTavernOfInsulted];
                insulted.reactOnInsult();
                for (int i = 0; i < guestCount; i++) {
                    if (i == indexInTavernOfBully || i == indexInTavernOfInsulted) {
                        continue;
                    }
                    guestsInside[i].influenceMood(insulted);
                }
                if (insulted.getMood() == Mood.BRAWLING) {
                    removeGuestAt(indexInTavernOfBully);
                    if (indexInTavernOfBully < indexInTavernOfInsulted) {
                        indexInTavernOfInsulted--;
                    }
                    removeGuestAt(indexInTavernOfInsulted);
                    banGuest(bully);
                    banGuest(insulted);
                    throw new BrawlException("A brawl occurred", new InsultException("Brawl occurred because of insult"));
                }

            }
            case Leave leaveEvent -> {
                int indexInTavern = indexInTavernOf(leaveEvent.guest());
                if (indexInTavern == NOT_IN_TAVERN) {
                    throw new NoSuchGuestException("There is no such guest in the tavern right now");
                }
                Guest leavingGuest = guestsInside[indexInTavern];
                removeGuestAt(indexInTavern);
                if (leavingGuest.getTab() != 0) {
                    banGuest(leavingGuest);
                    throw new UnpaidTabException("Guest left without fully paying his tab");
                }
            }
            case Pay payEvent -> {
                Guest payingGuest = getTavernGuestByName(payEvent.guest());
                payingGuest.pay(payEvent.amount());
            }
        }
    }

    @Override
    public Mood moodOf(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Guest names must not be null or blank");
        }
        Guest guest = getTavernGuestByName(name);
        return guest.getMood();
    }

    @Override
    public int tabOf(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Guest names must not be null or blank");
        }
        Guest guest = getTavernGuestByName(name);
        return guest.getTab();
    }

    @Override
    public String[] guestsInside() {
        String[] guestsInside = new String[guestCount];
        for (int i = 0; i < guestCount; i++) {
            guestsInside[i] = this.guestsInside[i].getName();
        }
        return guestsInside;
    }

    @Override
    public String[] bannedGuests() {
        String[] bannedGuests = new String[bannedCount];
        for (int i = 0; i < bannedCount; i++) {
            bannedGuests[i] = this.bannedGuests[i].getName();
        }
        return bannedGuests;
    }

    private int indexInTavernOf(String name) {
        for (int i = 0; i < guestCount; i++) {
            if (name.equals(guestsInside[i].getName())) {
                return i;
            }
        }
        return NOT_IN_TAVERN;
    }

    private boolean isBanned(String name) {
        for (int i = 0; i < bannedCount; i++) {
            if (name.equals(bannedGuests[i].getName())) {
                return true;
            }
        }
        return false;
    }

    private Guest getTavernGuestByName(String name) {
        int guestIndex = indexInTavernOf(name);
        if (guestIndex == NOT_IN_TAVERN) {
            throw new NoSuchGuestException("There is no such guest in the tavern right now");
        }
        return guestsInside[guestIndex];
    }

    private void removeGuestAt(int index) {
        for (int i = index; i < guestCount - 1; i++) {
            guestsInside[i] = guestsInside[i + 1];
        }
        guestsInside[guestCount - 1] = null;
        guestCount--;
    }

    private void banGuest(Guest guest) {
        if (bannedGuests.length == bannedCount) {
            Guest[] temp = new Guest[2 * bannedGuests.length];
            System.arraycopy(bannedGuests, 0, temp, 0, bannedGuests.length);
            bannedGuests = temp;
        }
        bannedGuests[bannedCount] = guest;
        bannedCount++;
    }
}