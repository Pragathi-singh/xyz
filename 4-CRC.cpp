
#include <iostream>
#include <string>
using namespace std;

string divide(string data, string gen)
{
    int n = gen.length();

    for (int i = 0; i <= data.length() - n; i++)
    {
        if (data[i] == '1')
        {
            for (int j = 0; j < n; j++)
            {
                if (data[i+j] == gen[j])
                    data[i+j] = '0';
                else
                    data[i+j] = '1';
            }
        }
    }

    return data.substr(data.length() - n + 1);
}

int main()
{
    string data, gen, temp, remainder, sent, received;

    cout << "Enter data bits: ";
    cin >> data;

    cout << "Enter generator bits: ";
    cin >> gen;

    // Add zeros
    temp = data;

    for (int i = 0; i < gen.length() - 1; i++)
        temp += '0';

    // Calculate CRC
    remainder = divide(temp, gen);

    sent = data + remainder;

    cout << "\nCRC remainder: " << remainder;
    cout << "\nData sent: " << sent;

    // Receiver side
    cout << "\nEnter received data: ";
    cin >> received;

    remainder = divide(received, gen);

    cout << "\nReceiver remainder: " << remainder;

    bool error = false;

    for (int i = 0; i < remainder.length(); i++)
    {
        if (remainder[i] == '1')
            error = true;
    }

    if (error == false)
        cout << "\nNo error detected.";
    else
        cout << "\nError detected.";

    return 0;
}
