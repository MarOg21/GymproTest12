

**GymPro — A Gym Management System**

 **Project Overview**

GymPro is a desktop-based Gym Management System that was made with Java and Java Swing. The application enables receptionists at gym facilities to be able to register members, manage memberships, record payments, monitor gym attendance and view activity history.

The project was developed around the Object-Oriented Programming (OOP) principles.

The system adopted Java collections, exception handling, file handling, interfaces and event-driven programming too.

**Technologies adopted in the development.**

- Java 17+ — Main programming language.

- Java Swing — Graphical user interface.

- Maven — Project configuration and build management.

- IntelliJ IDEA — Development environment.

- Java Properties — Local data storage.

- Java Collections — Member management, payments and activities.

**Main Features**

1. **Member Registration**

So receptionists can register new members using infos like their name, email address, phone number and also desired membership plan.

The system now automatically generates a unique member ID, such as M0001 or M0002 instead of just letting the receptionist manually assign the ID.

New registered members start with a PENDING membership status. Registration does not automatically activate their membership.

Duplicate email registrations are always rejected.

2. **Membership Management**

The Membership Management part allows receptionists to perform the following:

- Activate pending memberships.

- Choose either Basic, Premium or VIP membership plans.

- Select a membership duration.

- Renew all existing memberships.

- Upgrade or downgrade membership plans during renewal.

- Freeze active memberships.

- Unfreeze eligible memberships as long as it is not canceled or frozen

- Permanently cancel memberships.

- View all membership information and expiry dates.

Based on the selected plan, membership renewal now automatically calculates the new expiry date and records each payment.

3. **Membership Plans**

   The system supports three membership plans and they are:

Plan	Monthly Price	Benefits
Basic	€25	            Gym floor access
Premium	€45           	Gym floor access and classes
VIP  	€70	            All-access gym, classes and priority support

The plans are made with the use of inheritance and polymorphism.

4. **Check-In Management**

   Members can check into the gym one certain conditions like only when their membership is ACTIVE.

The system prevents:

- Check-ins prior to membership activation.

- Duplicate check-ins during the same calendar day.

- Check-ins with frozen, permanently canceled and expired memberships.

Each successful check-in is then recorded with info like the member ID and date/time.

5. **Check-in History**

   The Check-in History section shows all previous successful member check-ins.

Receptionists can perform filter search by using member ID, view check-in timestamps, and they can also export the displayed history to a CSV file.

6. **Payment Management**

   Payments are recorded on these conditions...whenever a membership is activated and when it is renewed.

The payment amount is then calculated using the preferred membership plan and the duration.

The Payments section displays member IDs, amounts, payment reasons and transaction timestamps.

Payments are just simulated for demon purposes. The application does not further connect to any real payment provider.

7. **Activity History and Reports**

   The Reports / Activity section records all operations done in the system, thus, including:

- Member registration

- Membership activation

- Membership renewal

- Membership freezing and unfreezing

- Payment documentations

- Member check-ins

- Permanent membership cancellation

- Records include timestamps, activity types, member IDs and descriptions.

- Users can be able to filter activity records and then export them as CSV files.

**Project Structure**

GymproTest12/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/gympro/
│   │           ├── Main.java
│   │           ├── model/
│   │           │   ├── ActivityHistory.java
│   │           │   ├── BasicPlan.java
│   │           │   ├── CheckIn.java
│   │           │   ├── Member.java
│   │           │   ├── MembershipPlan.java
│   │           │   ├── Payment.java
│   │           │   ├── Person.java
│   │           │   ├── PremiumPlan.java
│   │           │   ├── Receptionist.java
│   │           │   └── VIPPlan.java
│   │           ├── interfaces/
│   │           │   └── DisplayInfo.java
│   │           ├── service/
│   │           │   └── GymService.java
│   │           ├── repository/
│   │           │   ├── GymRepository.java
│   │           │   └── FileGymRepository.java
│   │           └── ui/
│   │               └── GymManagementFrame.java
│   └── test/
│       └── java/
│           └── com/gympro/
│               └── GymServiceSmokeTest.java
├── data/
├── pom.xml
├── README.md
└── .gitignore

**Object-Oriented Programming adoption**

- **Encapsulation**

Member information gets stored with private attributes. Getter methods and controlled membership methods are used to either access or alter information.

This now prevents other classes from directly changing important details in the membership.

- **Inheritance**
The Person is the abstract parent class for Member and Receptionist.

Both subclasses inherit information such as ID, name and email.

The Basic, Premium and VIP plans also inherit from the abstract MembershipPlan class.

- **Abstraction**
Abstract classes and interfaces define behaviors that other classes have to implement.

For example, MembershipPlan presents methods for getting plan names, monthly prices and the benefits.

The GymRepository interface defines methods for both saving and loading records.

- **Polymorphism**
Each membership plan has its own implementation of methods like getPlanBenefits() and getMonthlyPrice().

With these methods, the application then calculates payments without needing separate payment logic for every membership type.

The displayInfo() method is adopted differently too by both Member and Receptionist.

- **Data Storage**
GymPro uses Java Properties files to locally save application information.

The FileGymRepository class is in charge of loading and saving member information, payments, check-ins and activity history.

Saved information's restored whenever the application has been restarted.

The repository uses exception handling for file-related errors management and temporary files to prevent more risks of incomplete saves.

- **Error Handling and Validation**
The application contains validation to prevent certain invalid operations.

Examples are, checking registration infos, preventing duplicate emails, invalid membership durations rejection, stopping duplicate check-ins and preventing canceled memberships from being able to be renewed.
Java exceptions are used to convey errors, while Swing message dialogs shows info to the user.

**How to Run the Application**

- Download or clone the GymPro project.

- Open IntelliJ IDEA.

- Select File → Open and choose the project folder which contains pom.xml.

- Configure Java JDK 17 or newer.

- Allow IntelliJ to load the Maven project.

- Open src/main/java/com/gympro/Main.java.

- Tap run to start the application.

The application now opens with these tabs: Dashboard, Members, Membership Management, Check In, Check-in History, Payments and Reports / Activity.

For proper consistent data storage, first run the application with the project root as the working directory.

Application Verification
The project includes GymServiceSmokeTest.java to view operations like the member registration, automatic ID generation, membership activation, renewal, check-in restrictions, cancellation and data persistence.

The test can be run directly in IntelliJ IDEA.