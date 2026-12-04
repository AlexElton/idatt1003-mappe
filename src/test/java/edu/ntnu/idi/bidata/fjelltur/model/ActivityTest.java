package edu.ntnu.idi.bidata.fjelltur.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link Activity} class.
 *
 * <p>Test plan (written before the tests were implemented):</p>
 * <ul>
 *   <li><b>Positive:</b> a valid activity is created with correct field
 *       values; title and description can be changed; sharing with a person
 *       and with a group makes the activity shared; {@code makePrivate()}
 *       clears sharing; getters return the stored values; the type is stored
 *       case-insensitively and trimmed; duration, distance and rating default
 *       to 0 and can be set and read back; location defaults to an empty
 *       string and is trimmed when set.</li>
 *   <li><b>Negative:</b> {@code null} logger, {@code null} registration time
 *       and blank title throw exceptions in the constructor; blank title is
 *       rejected by the setter; {@code null} description is rejected;
 *       sharing with {@code null} person/group throws; sharing the same
 *       person twice does not duplicate the entry; an unknown or {@code null}
 *       activity type is rejected; non-positive duration, non-positive or
 *       non-finite distance, out-of-range rating and {@code null} or blank
 *       location are rejected.</li>
 * </ul>
 */
class ActivityTest {

  /** A valid logger used by most tests. */
  private final Person logger = new Person("Alex");

  /** A valid registration time used by most tests. */
  private final LocalDateTime registeredAt = LocalDateTime.of(2026, 10, 1, 12, 0);

  @Nested
  @DisplayName("Positive tests")
  @SuppressWarnings("unused")
  class PositiveTests {

    @Test
    @DisplayName("Creating an activity with valid data stores all field values")
    void creatingActivityWithValidDataStoresAllFields() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Tur til Besseggen",
          "Klassisk ryggtrase.", registeredAt);

      assertEquals(logger, activity.getLogger());
      assertEquals("Tur til Besseggen", activity.getTitle());
      assertEquals("Klassisk ryggtrase.", activity.getDescription());
      assertEquals(registeredAt, activity.getRegisteredAt());
      assertTrue(activity.isPrivate());
    }

    @Test
    @DisplayName("Title and description can be changed after creation")
    void titleAndDescriptionCanBeChanged() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Old title", "Old description", registeredAt);

      activity.setTitle("New title");
      activity.setDescription("New description");

      assertEquals("New title", activity.getTitle());
      assertEquals("New description", activity.getDescription());
    }

    @Test
    @DisplayName("Sharing with a person makes the activity shared")
    void sharingWithPersonMakesActivityShared() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);
      Person friend = new Person("Nora");

      activity.shareWith(friend);

      assertFalse(activity.isPrivate());
      assertEquals(List.of(friend), activity.getSharedWith());
    }

    @Test
    @DisplayName("Sharing with a group makes the activity shared")
    void sharingWithGroupMakesActivityShared() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);
      Group group = new Group("Fjellgjengen");

      activity.shareWith(group);

      assertFalse(activity.isPrivate());
      assertEquals(List.of(group), activity.getSharedWithGroups());
    }

    @Test
    @DisplayName("makePrivate clears all sharing and marks the activity private")
    void makePrivateClearsSharing() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);
      activity.shareWith(new Person("Nora"));
      activity.shareWith(new Group("Fjellgjengen"));

      activity.makePrivate();

      assertTrue(activity.isPrivate());
      assertTrue(activity.getSharedWith().isEmpty());
      assertTrue(activity.getSharedWithGroups().isEmpty());
    }

    @Test
    @DisplayName("Title is trimmed when set")
    void titleIsTrimmed() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "  Tur til Besseggen  ",
          "Description", registeredAt);

      assertEquals("Tur til Besseggen", activity.getTitle());
    }

    @Test
    @DisplayName("A valid type is stored trimmed")
    void validTypeIsStored() {
      Activity activity = new Activity(logger, Activity.TYPE_GLACIER_HIKE,
          "Title", "Description", registeredAt);

      assertEquals(Activity.TYPE_GLACIER_HIKE, activity.getType());
    }

    @Test
    @DisplayName("Type is matched case-insensitively and trimmed")
    void typeIsCaseInsensitiveAndTrimmed() {
      Activity activity = new Activity(logger, "  summit trip  ",
          "Title", "Description", registeredAt);

      assertEquals(Activity.TYPE_SUMMIT_TRIP, activity.getType());
    }

    @Test
    @DisplayName("Type can be changed after creation")
    void typeCanBeChanged() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      activity.setType(Activity.TYPE_GLACIER_HIKE);

      assertEquals(Activity.TYPE_GLACIER_HIKE, activity.getType());
    }

    @Test
    @DisplayName("Duration, distance and rating default to zero when not registered")
    void measurementsDefaultToZero() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      assertEquals(0, activity.getDurationMinutes());
      assertEquals(0.0, activity.getDistanceKm());
      assertEquals(0, activity.getRating());
    }

    @Test
    @DisplayName("Duration, distance and rating can be set and read back")
    void measurementsCanBeSetAndRead() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      activity.setDurationMinutes(180);
      activity.setDistanceKm(14.5);
      activity.setRating(4);

      assertEquals(180, activity.getDurationMinutes());
      assertEquals(14.5, activity.getDistanceKm());
      assertEquals(4, activity.getRating());
    }

    @Test
    @DisplayName("Location defaults to an empty string when not registered")
    void locationDefaultsToEmptyString() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      assertEquals("", activity.getLocation());
    }

    @Test
    @DisplayName("Location can be set and is trimmed")
    void locationCanBeSetAndIsTrimmed() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      activity.setLocation("  Gjendesheim  ");

      assertEquals("Gjendesheim", activity.getLocation());
    }
  }

  @Nested
  @DisplayName("Negative tests")
  @SuppressWarnings("unused")
  class NegativeTests {

    @Test
    @DisplayName("Creating an activity with null logger throws NullPointerException")
    void creatingActivityWithNullLoggerThrows() {
      NullPointerException exception = assertThrows(NullPointerException.class,
          () -> new Activity(null, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt));
      assertEquals("Logger must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Creating an activity with null registration time throws NullPointerException")
    void creatingActivityWithNullTimeThrows() {
      NullPointerException exception = assertThrows(NullPointerException.class,
          () -> new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", null));
      assertEquals("Registration time must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Creating an activity with blank title throws IllegalArgumentException")
    void creatingActivityWithBlankTitleThrows() {
      IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
          () -> new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "   ", "Description", registeredAt));
      assertEquals("Title must not be blank", exception.getMessage());
    }

    @Test
    @DisplayName("Creating an activity with null title throws NullPointerException")
    void creatingActivityWithNullTitleThrows() {
      NullPointerException exception = assertThrows(NullPointerException.class,
          () -> new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, null,
              "Description", registeredAt));
      assertEquals("Title must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Creating an activity with an unknown type throws IllegalArgumentException")
    void creatingActivityWithUnknownTypeThrows() {
      IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
          () -> new Activity(logger, "Space walk", "Title", "Description", registeredAt));
      assertEquals("Type must be one of: Mountain hike, Glacier hike, Summit trip",
          exception.getMessage());
    }

    @Test
    @DisplayName("Creating an activity with null type throws NullPointerException")
    void creatingActivityWithNullTypeThrows() {
      NullPointerException exception = assertThrows(NullPointerException.class,
          () -> new Activity(logger, null, "Title", "Description", registeredAt));
      assertEquals("Type must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Setting an unknown type throws IllegalArgumentException")
    void settingUnknownTypeThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> activity.setType("Skiing"));
      assertEquals("Type must be one of: Mountain hike, Glacier hike, Summit trip",
          exception.getMessage());
    }

    @Test
    @DisplayName("Setting a null type throws NullPointerException")
    void settingNullTypeThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      NullPointerException exception =
          assertThrows(NullPointerException.class, () -> activity.setType(null));
      assertEquals("Type must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Setting a non-positive duration throws IllegalArgumentException")
    void settingNonPositiveDurationThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      IllegalArgumentException zeroException =
          assertThrows(IllegalArgumentException.class, () -> activity.setDurationMinutes(0));
      assertEquals("Duration must be positive", zeroException.getMessage());
      IllegalArgumentException negativeException =
          assertThrows(IllegalArgumentException.class, () -> activity.setDurationMinutes(-30));
      assertEquals("Duration must be positive", negativeException.getMessage());
    }

    @Test
    @DisplayName("Setting a non-positive distance throws IllegalArgumentException")
    void settingNonPositiveDistanceThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      IllegalArgumentException zeroException =
          assertThrows(IllegalArgumentException.class, () -> activity.setDistanceKm(0));
      assertEquals("Distance must be a positive, finite number", zeroException.getMessage());
      IllegalArgumentException negativeException =
          assertThrows(IllegalArgumentException.class, () -> activity.setDistanceKm(-5.5));
      assertEquals("Distance must be a positive, finite number", negativeException.getMessage());
    }

    @Test
    @DisplayName("Setting a non-finite distance throws IllegalArgumentException")
    void settingNonFiniteDistanceThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      IllegalArgumentException nanException =
          assertThrows(IllegalArgumentException.class, () -> activity.setDistanceKm(Double.NaN));
      assertEquals("Distance must be a positive, finite number", nanException.getMessage());
      IllegalArgumentException infiniteException = assertThrows(IllegalArgumentException.class,
          () -> activity.setDistanceKm(Double.POSITIVE_INFINITY));
      assertEquals("Distance must be a positive, finite number", infiniteException.getMessage());
    }

    @Test
    @DisplayName("Setting a rating outside 1 to 5 throws IllegalArgumentException")
    void settingRatingOutOfRangeThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      IllegalArgumentException zeroException =
          assertThrows(IllegalArgumentException.class, () -> activity.setRating(0));
      assertEquals("Rating must be between 1 and 5", zeroException.getMessage());
      IllegalArgumentException tooHighException =
          assertThrows(IllegalArgumentException.class, () -> activity.setRating(6));
      assertEquals("Rating must be between 1 and 5", tooHighException.getMessage());
      IllegalArgumentException negativeException =
          assertThrows(IllegalArgumentException.class, () -> activity.setRating(-1));
      assertEquals("Rating must be between 1 and 5", negativeException.getMessage());
    }

    @Test
    @DisplayName("Setting a null location throws NullPointerException")
    void settingNullLocationThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      NullPointerException exception =
          assertThrows(NullPointerException.class, () -> activity.setLocation(null));
      assertEquals("Location must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Setting a blank location throws IllegalArgumentException")
    void settingBlankLocationThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE,
          "Title", "Description", registeredAt);

      IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> activity.setLocation("   "));
      assertEquals("Location must not be blank", exception.getMessage());
    }

    @Test
    @DisplayName("Setting a blank title throws IllegalArgumentException")
    void settingBlankTitleThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);

      IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> activity.setTitle("  "));
      assertEquals("Title must not be blank", exception.getMessage());
    }

    @Test
    @DisplayName("Setting a null description throws NullPointerException")
    void settingNullDescriptionThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);

      NullPointerException exception =
          assertThrows(NullPointerException.class, () -> activity.setDescription(null));
      assertEquals("Description must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Sharing with null person throws NullPointerException")
    void sharingWithNullPersonThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);

      NullPointerException exception =
          assertThrows(NullPointerException.class, () -> activity.shareWith((Person) null));
      assertEquals("Person to share with must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Sharing with null group throws NullPointerException")
    void sharingWithNullGroupThrows() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);

      NullPointerException exception =
          assertThrows(NullPointerException.class, () -> activity.shareWith((Group) null));
      assertEquals("Group to share with must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Sharing the same person twice does not duplicate the entry")
    void sharingSamePersonTwiceDoesNotDuplicate() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);
      Person friend = new Person("Nora");

      activity.shareWith(friend);
      activity.shareWith(new Person("Nora"));

      assertEquals(1, activity.getSharedWith().size());
    }

    @Test
    @DisplayName("The shared-with list cannot be modified from outside")
    void sharedWithListIsUnmodifiable() {
      Activity activity = new Activity(logger, Activity.TYPE_MOUNTAIN_HIKE, "Title", "Description", registeredAt);

      UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
          () -> activity.getSharedWith().add(new Person("Nora")));
      assertNotNull(exception);
    }
  }

  @Test
  @DisplayName("Persons with the same name are equal")
  void personsWithSameNameAreEqual() {
    assertEquals(new Person("Nora"), new Person("nora"));
    assertNotEquals(new Person("Nora"), new Person("Jonas"));
  }
}
