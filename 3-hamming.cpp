#include<iostream>
#include<string>
using namespace std;

int main(){
    string data,received;
    int h[8],r[8];

    cout<<"Enter 4-bit data: ";
    cin>>data;

    int d1=data[0]-'0';
    int d2=data[1]-'0';
    int d3=data[2]-'0';
    int d4=data[3]-'0';

    h[3]=d1;
    h[5]=d2;
    h[6]=d3;
    h[7]=d4;

    h[1]=h[3]^h[5]^h[7];
    h[2]=h[3]^h[6]^h[7];
    h[4]=h[5]^h[6]^h[7];

    cout<<"Hamming code: ";
    for(int i=1;i<=7;i++){
        cout<<h[i];
    }

    //received code
    cout<<"\nEnter the received 7-bit code: ";
    cin>>received;

    for(int i=1;i<=7;i++){
        r[i]=received[i-1]-'0';
    }

    int s1=r[1]^r[3]^r[5]^r[7];
    int s2 = r[2] ^ r[3] ^ r[6] ^ r[7];
    int s4 = r[4] ^ r[5] ^ r[6] ^ r[7];

    int error=s1+s2*2+s4*4;

    if(error==0){
        cout<<"\nNo error detected";
    }
    else{
        cout<<"\nError at posistion: "<<error;

        r[error]=r[error]^1;

        cout<<"\nCorrected code: ";
        for(int i=1;i<=7;i++)
            cout<<r[i];
    }
    return 0;
}