package com.sportsclub.service;

import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.model.Coach;
import com.sportsclub.model.FitnessClass;
import com.sportsclub.model.IndividualSport;
import com.sportsclub.model.Member;
import com.sportsclub.model.Person;
import com.sportsclub.model.RegularMember;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.model.VIPMember;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GenericSorter} covering primitives, edge cases,
 * and polymorphic model hierarchies.
 */
class GenericSorterTest {

    @Test
    void sort_integers_ordersAscending() {
        ArrayList<Integer> numbers = new ArrayList<>(List.of(40, 10, 30, 20, 10));
        GenericSorter.sort(numbers);
        assertEquals(List.of(10, 10, 20, 30, 40), numbers);
    }

    @Test
    void sort_emptyAndSingleElement_doesNotThrow() {
        ArrayList<String> empty = new ArrayList<>();
        assertDoesNotThrow(() -> GenericSorter.sort(empty));
        assertTrue(empty.isEmpty());

        ArrayList<String> single = new ArrayList<>(List.of("OnlyOne"));
        GenericSorter.sort(single);
        assertEquals(List.of("OnlyOne"), single);
    }

    @Test
    void sort_nullList_doesNotThrow() {
        assertDoesNotThrow(() -> GenericSorter.sort(null));
    }

    @Test
    void sort_polymorphicPeople_ordersAlphabeticallyByName() throws InvalidInputException {
        ArrayList<Person> people = new ArrayList<>();
        people.add(new RegularMember(1, "Ziad Ali", "ziad@example.com", "01000000001"));
        people.add(new Coach(2, "Ahmed Samir", "ahmed@example.com", "01000000002", "Swimming", 9000, 4));
        people.add(new VIPMember(3, "Mona Adel", "mona@example.com", "01000000003", 0.20, true));

        GenericSorter.sort(people);

        assertEquals("Ahmed Samir", people.get(0).getName());
        assertEquals("Mona Adel", people.get(1).getName());
        assertEquals("Ziad Ali", people.get(2).getName());
    }

    @Test
    void sort_memberSubtypes_worksWithComparableSuperBound() throws InvalidInputException {
        ArrayList<Member> members = new ArrayList<>();
        members.add(new RegularMember(2, "Youssef", "y@example.com", "01011111111"));
        members.add(new VIPMember(1, "Amira", "a@example.com", "01022222222", 0.15, false));

        GenericSorter.sort(members);

        assertEquals("Amira", members.get(0).getName());
        assertEquals("Youssef", members.get(1).getName());
    }

    @Test
    void sort_sportsActivities_ordersByMonthlyFeeThenName() throws InvalidInputException {
        ArrayList<SportsActivity> activities = new ArrayList<>();
        activities.add(new IndividualSport(1, "Tennis", 500, 8, true, 120));   // 620
        activities.add(new FitnessClass(2, "Yoga", 250, 12, "Low", 2));        // 300
        activities.add(new TeamSport(3, "Basketball", 250, 15, 5, "Court A")); // 300 (before Yoga alphabetically)

        GenericSorter.sort(activities);

        assertEquals("Basketball", activities.get(0).getName());
        assertEquals("Yoga", activities.get(1).getName());
        assertEquals("Tennis", activities.get(2).getName());
    }
}