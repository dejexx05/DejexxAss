#include <stdio.h>
#include <stdlib.h>

// Function to handle the Linear Congruential Method (LCM)
void runLCM()
{
    int n;
    long a, c, m, x_current;

    printf("\n--- Linear Congruential Method (LCM) ---\n");
    printf("Enter Seed (X0): ");
    scanf("%ld", &x_current);
    printf("Enter Multiplier (a): ");
    scanf("%ld", &a);
    printf("Enter Increment (c): ");
    scanf("%ld", &c);
    printf("Enter Modulus (m): ");
    scanf("%ld", &m);
    printf("How many numbers to generate? ");
    scanf("%d", &n);

    printf("\nResults:\n");
    printf("i\tXi\tRi (Random Number)\n");
    printf("-----------------------------------\n");

    for (int i = 1; i <= n; i++)
    {
        // The Formula: Xi+1 = (aXi + c) mod m
        x_current = (a * x_current + c) % m;

        // Ri = Xi / m
        float r = (float)x_current / m;

        printf("%d\t%ld\t%.4f\n", i, x_current, r);
    }
}

// Function to handle the Middle Square Method
void runMiddleSquare()
{
    int n;
    long seed;

    printf("\n--- Middle Square Method ---\n");
    printf("Enter 4-digit Seed: ");
    scanf("%ld", &seed);
    printf("How many numbers to generate? ");
    scanf("%d", &n);

    printf("\nResults:\n");
    printf("i\tXi\tRi (Random Number)\n");
    printf("-----------------------------------\n");

    long current_x = seed;
    for (int i = 1; i <= n; i++)
    {
        // 1. Square the number
        long squared = current_x * current_x;

        // 2. Extract middle digits
        // For a 4-digit number, we want digits from index 2 to 5.
        // We divide by 100 to remove the last 2 digits,
        // then modulo 10000 to keep the next 4 digits.
        long middle = (squared / 100) % 10000;

        current_x = middle;
        float r = (float)current_x / 10000;

        printf("%d\t%04ld\t%.4f\n", i, current_x, r);
    }
}

int main()
{
    int choice;

    while (1)
    {
        printf("\n====================================");
        printf("\n  LECTURE 5: RANDOM NUMBER GEN MENU");
        printf("\n====================================");
        printf("\n1. Linear Congruential Method");
        printf("\n2. Middle Square Method");
        printf("\n3. Exit");
        printf("\nSelect choice: ");
        scanf("%d", &choice);

        if (choice == 1)
            runLCM();
        else if (choice == 2)
            runMiddleSquare();
        else if (choice == 3)
            break;
        else
            printf("Invalid Choice!\n");
    }

    return 0;
}