# Project Name: Robarts Shelf Finder
## Team Information
### Team Members
- Emma Yuezhi Liu
- Ayesha Abdul-Cader
- Maria Eduarda Melo Queiroz
- David Shen
---
## Project Description
### Information/Utility
Students often know what they want to read about but not where it’s shelved, and Library of Congress call numbers are
confusing if you’ve never used them. Shelf Finder takes a topic or call number and tells you exactly which Robarts books
match and where they are. It’s for U of T students and researchers,
especially first-years and anyone new to Robarts, and for library staff answering “where would I find…” questions.

---
## User Stories
### User Story 1
“As a user, I want to enter a Library of Congress call number and see which classifications it falls under, so I can better understand how books are organized”
### User Story 2
"As a user, I want to enter a topic and see its matching classifications and their ancestors, so I can understand how that subject is categorized
### User Story 3
“As a user, I want to enter a topic like "english" and see the related Robarts books, so I can browse a section the way I would in person.”
### User Story 4
“As a user, I want to see which floor a book’s call number is on, so I can go straight to the right part of the stacks.”
### User Story 5
“As a user, I want to save books to a list, so I can record the books I am interested in.”
### User Story 6
“As a user, I want to remove books from a list, so I can remove books irrelevant to my current search goal.”
### User Story 7
“As a user, I want to keep a list that’s still there next time I open the app, so I can collect sources over several visits.”

---
## Use Cases
### Use Case 1: Explain a Call Number
**Lead:** Maria Eduarda Melo Queiroz (Duda)
 
**Main Flow:**
1. The user enters a call number (e.g. QA76.73).
2. The system checks that it is a valid Library of Congress call number.
3. The system finds classification ranges that contain the number and match the class letters.
4. The system finds the parent classifications for each match.
5. The system shows the subjects the call number belongs to, from the broadest class to the most specific (e.g., *Q: Science → QA1-939: Mathematics → QA71-90: Instruments and machines → QA75-76.95: Calculating Machines → QA75.5-76.95: Electronic computers. Computer science*).

**Alternative Flows:**
- The call number isn't valid (e.g., a Dewey number) → The system says so and shows an example.
- No specific subject is known for that call number → The system shows the broadest subject it can identify and says no more specific subject is available.
- No specific numerical match → The system attempts to find broader classifications based on the class letters. It identifies these results as fallbacks rather than exact numerical matches.
### Use Case 2: Find Classifications by Topic
**Lead:** Maria Eduarda Melo Queiroz (Duda)

**Main Flow:**
1. The user selects the topic search option and enters a topic (e.g. Computer science).
2. The system searches the Library of Congress classification subjects for descriptions containing the entered topic.
3. The system finds all classifications whose subject descriptions match the topic.
4. The system recovers the parent classifications for each match.
5. The system displays the matching classifications and their ancestors, from the broadest to the most specific (e.g. *Q: Science → QA1-939: Mathematics → QA71-90: Instruments and machines → QA75.5-76.95: Electronic computers. Computer science*).

**Alternative Flows:**
- Empty topic → The system asks the user to enter a topic.
- No matching subjects → The system tells the user no classifications were found and suggests trying a broader topic.
- Multiple matching classifications → The system displays each match with its corresponding parent classifications.
### Use Case 3: Search by Topic
**Lead:** David Shen
 
**Main Flow:**
1. The user enters a topic.
2. The system searches the U of T Libraries catalogue for books on that topic.
3. The system keeps only books held in the Robarts stacks.
4. The system shows the matching books with title, author, year and call number, in shelf order.

**Alternative Flows:**
- The topic is empty → The system asks for a topic.
- No Robarts books match → The system says so and suggests a broader topic.
- The catalogue can't be reached → The system says so and asks the user to try again.
### Use Case 4: Find It in Robarts
**Lead:** Ayesha Abdul-Cader
 
**Main Flow:**
1. The student enters a call number (e.g. copied from a search result).
2. The system finds the section of the Robarts stacks whose call number range includes it.
3. The system shows the floor, the colour of the section, and the call number range shelved there.

**Alternative Flows:**
- The call number isn't a valid Library of Congress call number (e.g. a Dewey number) → The system says it can't place that call number and shows an example.
- The call number isn't shelved in the Robarts stacks (e.g. it comes before every section, or is in a class Robarts doesn't shelve, like M for music) → The system says Robarts doesn't shelve it, that it may be in another U of T library, and suggests asking at a library service desk.
### Use Case 5: Save Book to Reading List
**Lead:** Emma Yuezhi Liu
 
**Main Flow:**
1. The user selects a book from search results and asks to save it.
2. The system adds the book to the reading list and stores the list.
3. The system confirms the book was saved.
4. When the user reopens the app, the saved books are still in the reading list.

**Alternative Flows:**
- The book is already in the reading list → The system says so, and the list is unchanged.
- The list can't be stored → The system says the book wasn't saved and that the user may try again.
### Use Case 6: Remove Book from Reading List
**Lead:** Emma Yuezhi Liu

**Main Flow:**
1. The user selects a book from the reading list and asks to remove it.
2. The system removes the book from the reading list and stores the list.
3. The system shows the updated reading list and confirms the book was removed.
4. When the user reopens the app, the book is still gone.

**Alternative Flows:**
- The book is no longer in the reading list → The system says so, and the list is unchanged.
- The list can't be stored → The system says the book wasn't removed and that the user may try again.
### Use Case 7: Load Reading List
**Lead:** Emma Yuezhi Liu

**Main Flow:**
1. The user opens the app.
2. The system retrieves the reading list the user saved earlier.
3. The system shows the saved books in the reading list.

**Alternative Flows:**
- The user has never saved a book (e.g. first time using app) -> The system shows an empty reading list.
- The saved list can't be read -> The system says the saved list couldn't be loaded and shows an empty reading list.

---
## Entities
### Entity 1: Book
A book from the U of T catalogue: book ID, title, author, and call number. The book ID is the identifier for a book, so
the same book is never saved twice.

### Entity 2: CallNumber
A Library of Congress call number split into its parts: class letters (`PN`), class number (`6728`), cutters (`P4`, `S245515`) and any remainder (`2013`). Call numbers can be compared, so they can be put in shelf order and checked against a range. Class-only values like `DA` are allowed.

### Entity 3: Classification
Represents a subject within the Library of Congress Classification system. They can check whether a numerical value falls within their range, and their parent IDs allow the system to build classification hierarchies.

Each classification stores:
- Classification ID
- Class prefix
- Numerical start and end
- Subject description
- Parent classification ID
- Obsolete-start and obsolete-end flags

### Entity 4: FloorSection
One colour-coded section of the Robarts stacks: its floor, colour, and the first and last call numbers shelved there. Can tell whether a call number falls inside it.

### Entity 5: ReadingList
Books saved by the user. It can add and remove a book.

---
## API Usage

**API Name:** University of Toronto Libraries catalogue, through the Alma SRU (Search/Retrieve via URL) service
 
**Documentation:** [Ex Libris Alma: SRU/SRW Search](https://knowledge.exlibrisgroup.com/Alma/Product_Documentation/010Alma_Online_Help_(English)/090Integrations_with_External_Systems/030Resource_Management/190SRU_SRW_Search)
 
**Base URL:** `https://ca01.alma.exlibrisgroup.com/view/sru/01UTORONTO_INST`
 
**Example request** (subject search, first 3 records, MARCXML):
```
https://ca01.alma.exlibrisgroup.com/view/sru/01UTORONTO_INST?version=1.2&operation=searchRetrieve&recordSchema=marcxml&query=alma.subjects=climate&maximumRecords=3
```
 
**Access:** No API key is needed. UTL confirmed there are no rate limits, attribution requirements or end date. Ayesha is the team's contact with UTL.
 
**How it is used in the program:**
- **Search by Topic** sends a subject query and builds a `Book` from each record held in the Robarts stacks.
- **Find It in Robarts** takes a book's Robarts call number from those records and looks it up in our own floor table (`robarts_floors.csv`), which isn't part of the API.
- **Save a Book to a Reading List** stores each book's catalogue ID (MMS ID) so the saved book can be identified later.
Each response is a list of MARC21 records in XML. The fields we read are:
 
| MARC field | Meaning | Used for |
|---|---|---|
| `001` | MMS ID (the record's unique ID) | `Book` ID, saved reading list |
| `245` $a | Title | Displayed in results |
| `100` $a | Main author | Displayed in results |
| `264` $c (or `260` $c) | Publication year | Displayed in results |
| `AVA` | Physical holdings, one field per library/location | Robarts filter, call number |
 
Within each `AVA` field:
 
| Subfield | Meaning | Example |
|---|---|---|
| $b | Library code | `ROBARTS` |
| $j | Location code | `STACKS` |
| $d | Call number at that library | `PR4579 .J64 2005` |
 
A book counts as being in the Robarts stacks when it has an `AVA` field with `$b = ROBARTS` and `$j = STACKS`. We take the call number from that field's `$d` rather than from the `050` field, because the copy a library holds can have a different call number from the one in the catalogue record.
 
E-books carry an `AVE` field instead of `AVA` and are skipped, since they aren't on a shelf.

---
## Design Diagrams
### UML Class Diagram
[Search use case UML](https://github.com/uuezhi0/team-project/blob/main/SearchUseCaseUML.png)
// TODO

**Find It in Robarts**

![Find It in Robarts UML class diagram](Find_in_Robarts_UML_Class_Diagram.png)

### Sequence Diagrams
// TODO

---
## How to Run
[Instructions for running the program.]
### Requirements
- Java JDK 11 or later
- Maven
- Internet connection (to access UofT Libraries catalogue)

### Running Application
1. Clone the repository.
2. Open the project in IntelliJ IDEA as a Maven project.
3. Allow Maven to download required dependencies.
4. Navigate to `src/main/java/app/Main.java`.
5. Run the `main` method.

### Running Tests
Run `mvn test` from the project root; alternatively you may run the tests under `src/test/java` using IntelliJ IDEA.

### Data Persistence
The application auto-creates `reading_list.json` in the working directory when a reading list is saved. Saved books
are restored when app is reopened.

Classification and Robarts Library floor data are included in `src/main/resources`.

---
## Notes
[Any additional project information.]
// TODO
