
#include <iostream>
#include <string>
using namespace std;

void display(string bits, int signal[], string title)
{
    int n = bits.length();

    cout << "\n" << title << "\n";

    cout << "Bits : ";
    for (int i = 0; i < n; i++)
        cout << "     " << bits[i] << "      ";

    cout << "\n+V   : ";
    for (int i = 0; i < 2 * n; i++)
    {
        if (signal[i] == 1)
            cout << "----  ";
        else
            cout << "      ";
    }

    cout << "\n0V   : ";

    cout << "\n-V   : ";
    for (int i = 0; i < 2 * n; i++)
    {
        if (signal[i] == -1)
            cout << "----  ";
        else
            cout << "      ";
    }

    cout << "\n";
}

void manchester(string bits)
{
    int signal[2000];

    for (int i = 0; i < bits.length(); i++)
    {
        if (bits[i] == '0')
        {
            signal[2 * i] = 1;
            signal[2 * i + 1] = -1;
        }
        else
        {
            signal[2 * i] = -1;
            signal[2 * i + 1] = 1;
        }
    }

    display(bits, signal, "MANCHESTER ENCODING");
}

void differentialManchester(string bits)
{
    int signal[2000];
    int level = 1;

    for (int i = 0; i < bits.length(); i++)
    {
        if (bits[i] == '0')
            level = -level;

        signal[2 * i] = level;

        level = -level;

        signal[2 * i + 1] = level;
    }

    display(bits, signal, "DIFFERENTIAL MANCHESTER");
}

int main()
{
    string bits;

    cout << "Enter binary data: ";
    cin >> bits;

    manchester(bits);
    differentialManchester(bits);

    return 0;
}

